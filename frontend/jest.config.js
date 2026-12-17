module.exports = {
  testEnvironment: 'jsdom',
  setupFiles: ['<rootDir>/src/test/polyfills.js'],
  setupFilesAfterEnv: ['<rootDir>/src/test/setup.js'],
  testMatch: ['<rootDir>/src/**/*.test.{js,jsx}'],
  moduleNameMapper: {
    '\\.(css)$': '<rootDir>/src/test/styleMock.js',
    // Use axios' CommonJS build (Jest cannot load its ESM browser entry).
    '^axios$': 'axios/dist/node/axios.cjs',
  },
  transform: { '^.+\\.[jt]sx?$': 'babel-jest' },
};
