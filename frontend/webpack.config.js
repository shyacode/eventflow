const path = require('path');
const webpack = require('webpack');
const HtmlWebpackPlugin = require('html-webpack-plugin');
const MiniCssExtractPlugin = require('mini-css-extract-plugin');

// The backend (CorsConfig) only allows http://localhost:5173 and http://localhost:4173.
const DEV_PORT = 5173;
const DEFAULT_API = 'http://localhost:8081/api';

module.exports = (env, argv) => {
  const isProd = argv.mode === 'production';

  return {
    mode: isProd ? 'production' : 'development',
    entry: './src/main.jsx',
    output: {
      path: path.resolve(__dirname, 'dist'),
      publicPath: isProd ? '/eventflow/' : '/',
        //  publicPath: '/',
      filename: isProd ? 'assets/js/[name].[contenthash:8].js' : 'assets/js/[name].js',
      chunkFilename: isProd ? 'assets/js/[name].[contenthash:8].js' : 'assets/js/[name].js',
      assetModuleFilename: 'assets/media/[name].[hash:8][ext]',
      clean: true,
    },
    resolve: { extensions: ['.jsx', '.js'] },
    module: {
      rules: [
        {
          test: /\.jsx?$/,
          exclude: /node_modules/,
          use: { loader: 'babel-loader', options: { cacheDirectory: true } },
        },
        {
          test: /\.css$/,
          use: [isProd ? MiniCssExtractPlugin.loader : 'style-loader', 'css-loader'],
        },
        { test: /\.(woff2?|ttf|eot|svg|png|jpe?g|gif)$/i, type: 'asset/resource' },
      ],
    },
    plugins: [
      new HtmlWebpackPlugin({ template: './public/index.html', favicon: './public/favicon.svg' }),
      new webpack.DefinePlugin({
        'process.env.API_BASE_URL': JSON.stringify(process.env.API_BASE_URL || DEFAULT_API),
      }),
      ...(isProd ? [new MiniCssExtractPlugin({ filename: 'assets/css/[name].[contenthash:8].css' })] : []),
    ],
    optimization: { splitChunks: { chunks: 'all' } },
    performance: { hints: false },
    devtool: isProd ? 'source-map' : 'eval-cheap-module-source-map',
    devServer: {
      host: 'localhost',
      port: DEV_PORT,
      historyApiFallback: true, // lets React Router handle /events, /venues, ...
      hot: true,
      open: false,
      client: { overlay: true },
    },
  };
};
