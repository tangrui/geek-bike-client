import configparser
import os

TOTP_SECTION = 'TOTP'
MQTT_SECTION = 'MQTT'
SWITCH_SECTION = 'SWITCH'
GYROSCOPE_SECTION = 'GYROSCOPE'


class Configuration:

    def __init__(self, config_file):
        self.config = configparser.ConfigParser(allow_no_value=True)
        self.config.read_file(config_file)

    def __get_value(self, section, key):
        return self.config[section][key]

    @property
    def secret(self):
        return self.__get_value(TOTP_SECTION, 'Secret')

    @property
    def client_id(self):
        return self.__get_value(MQTT_SECTION, 'ClientId')

    @property
    def broker_address(self):
        return self.__get_value(MQTT_SECTION, 'BrokerAddress')

    @property
    def input_pin(self):
        return int(self.__get_value(SWITCH_SECTION, 'InputPin'))

    @property
    def bounce_time(self):
        return int(self.__get_value(SWITCH_SECTION, 'BounceTime'))

    @property
    def device_name(self):
        return self.__get_value(GYROSCOPE_SECTION, 'DeviceName')

    @property
    def baudrate(self):
        return int(self.__get_value(GYROSCOPE_SECTION, 'Baudrate'))
