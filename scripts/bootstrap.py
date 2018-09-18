import logging
import logging.config
import signal
import yaml

from bike import GeekBike
from config import Configuration

DEFAULT_CONFIG_FILE = 'bootstrap.conf'


def bootstrap():
    logger = logging.getLogger(__name__)
    logger.info('Bootstrapping...')

    config_file = open(DEFAULT_CONFIG_FILE, 'r')
    config = Configuration(config_file)
    bike = GeekBike(config)
    bike.start()

    try:
        signal.pause()
    except KeyboardInterrupt as e:
        pass
    finally:
        print
        bike.stop()
        logger.info('Bye!')


if __name__ == '__main__':
    logging.config.dictConfig(yaml.load(open('logging.yml')))
    bootstrap()
