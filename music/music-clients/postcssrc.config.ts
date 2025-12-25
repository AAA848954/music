import type { Config } from 'postcss-load-config';

const config: Config = {
  plugins: {
    'postcss-import': {},
    'postcss-url': {},
    autoprefixer: {}
  }
};

export default config;


