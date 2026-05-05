const { createTestDatabase, clearTestDatabase } = require('./tests/helpers/testSetup');

if (process.env.NODE_ENV === 'test') {
  require('dotenv').config({ path: '.env.test' });
}

let appServer = null;

module.exports = async () => {
  console.log('Setting up test environment...');
  
  try {
    await createTestDatabase();
    console.log('Test database initialized');
  } catch (error) {
    console.warn('Test database setup warning:', error.message);
  }
};
