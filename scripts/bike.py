import logging
import paho.mqtt.client as mqtt
import pyotp
import RPi.GPIO as GPIO
import serial
import threading
import time

# from logging import getLogger


class GeekBike:

    def __init__(self, config):
        self.logger = logging.getLogger(__name__)
        self.config = config

        self.totp = pyotp.TOTP(self.config.secret)
        self.mqtt_client = None
        self.gyro_sensor = None

        self.stop_event = threading.Event()
        self.acc_counter = 0

    def start(self):
        self.__setup_mqtt_client()
        self.__setup_switch()
        self.__setup_gyro()

    def __setup_mqtt_client(self):
        self.mqtt_client = mqtt.Client(self.config.client_id)
        self.mqtt_client.on_connect = self.__on_connect
        self.mqtt_client.connect(self.config.broker_address)
        self.mqtt_client.loop_start()
        self.logger.info('Connect MQTT client(%s) to address %s.',
            self.config.client_id, self.config.broker_address)

    def __setup_switch(self):
        GPIO.setmode(GPIO.BCM)
        GPIO.setup(self.config.input_pin, GPIO.IN, pull_up_down=GPIO.PUD_DOWN)
        GPIO.add_event_detect(
            self.config.input_pin,
            GPIO.RISING,
            # GPIO.FALLING,
            callback=self.__on_signal,
            bouncetime=self.config.bounce_time)
        self.logger.info('Setup photoelectric switch on GPIO PIN %s.',
            self.config.input_pin)

    def __setup_gyro(self):
        self.gyro_sensor = serial.Serial(
            port=self.config.device_name, baudrate=self.config.baudrate, timeout=1)
        self.logger.info('Open serial port %s with baudrate %s.',
            self.gyro_sensor.name, self.config.baudrate)

        gyro_sensor_initialized = False
        retry_times = 0
        while True:
            gyro_data = self.gyro_sensor.read(size=1)
            if gyro_data == b'\x55':
                self.gyro_sensor.read(size=10)
                self.logger.info('Read from gyroscope sensor successfully!')
                gyro_sensor_initialized = True
                break
            else:
                retry_times += 1
                if retry_times == 10:
                    self.logger.error('Failed to read from gyroscope sensor.')
                    gyro_sensor_initialized = False
                    break

                self.logger.error('Package head not read, retry %d...', retry_times)

        if gyro_sensor_initialized:
            threading.Thread(target=self.__read_angles).start()
            self.logger.info('Start reading angles.')
        else:
            self.logger.error('Failed to setup gyroscope sensor.')

    def stop(self):
        self.stop_event.set()
        self.logger.info('Stop reading angles.')
        time.sleep(1)

        self.gyro_sensor.close()
        self.logger.info('Close serial port %s.', self.gyro_sensor.name)

        GPIO.cleanup()
        self.logger.info('Clean up GPIOs.')

        self.mqtt_client.loop_stop()
        self.mqtt_client.disconnect()
        self.logger.info('Disconnect from MQTT broker.')

    def __on_connect(self, client, obj, flags, rc):
        if rc == 0:
            self.logger.info('Connected to MQTT broker!')
        else:
            self.logger.error('Connect to MQTT broker failed, result=%s.', rc)

    def __on_signal(self, channel):
        self.acc_counter += 1
        token = self.totp.now()
        self.logger.info('counter=%s, token=%s', self.acc_counter, token)
        self.__publish_data('/mqtt/acc', token)

    def __read_angles(self):
        retry_times = 0
        error_occured = False
        while (not self.stop_event.is_set()):
            if error_occured:
                retry_times += 1
                if retry_times == 10:
                    self.logger.error('Giveup.')
                    break

                self.logger.error('Failed to read from gyroscope sensor, retry %d...', retry_times)

            gyro_data = self.gyro_sensor.read(size=11)
            if len(gyro_data) != 11:
                self.logger.error('Invalid data length.')
                self.logger.debug('length=%s, data=%s', len(gyro_data), gyro_data)
                error_occured = True
                continue

            if gyro_data[0] != 0x55:
                self.logger.error('Package not begins with 0x55.')
                error_occured = True
                continue

            error_occured = False
            if gyro_data[1] == 0x53:
                angle_x = ((gyro_data[3] << 8) | (gyro_data[2] & 0xff)) / 32768 * 180
                angle_y = ((gyro_data[5] << 8) | (gyro_data[4] & 0xff)) / 32768 * 180
                angle_z = ((gyro_data[7] << 8) | (gyro_data[6] & 0xff)) / 32768 * 180
                #angle_x = int.from_bytes(gyro_data[2:4], byteorder='little') / 32768 * 180
                #angle_y = int.from_bytes(gyro_data[4:6], byteorder='little') / 32768 * 180
                #angle_z = int.from_bytes(gyro_data[6:8], byteorder='little') / 32768 * 180
                angle_x = round(angle_x if angle_x <= 180 else angle_x - 360, 1)
                angle_y = round(angle_y if angle_y <= 180 else angle_y - 360, 1)
                angle_z = round(angle_z if angle_z <= 180 else angle_z - 360, 1)
                self.logger.debug('Angles: x=%s, y=%s, z=%s', angle_x, angle_y, angle_z)
                self.__publish_data('/mqtt/yaw', '[{0},{1},{2}]'.format(angle_x, angle_y, angle_z))

    def __publish_data(self, topic, data):
        try:
            self.mqtt_client.publish(topic, data)
        except Exception as ex:
            self.logger.error(ex)
