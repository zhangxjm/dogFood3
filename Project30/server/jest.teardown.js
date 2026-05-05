const { clearTestDatabase } = require('./tests/helpers/testSetup');

if (process.env.NODE_ENV === 'test') {
  require('dotenv').config({ path: '.env.test' });
}

module.exports = async () => {
  console.log('Tearing down test environment...');
  
  try {
    await clearTestDatabase();
    console.log('Test database cleared');
  } catch (error) {
    console.warn('Test database teardown warning:', error.message);
  }
};
