process.env.NODE_ENV = 'test';
process.env.JWT_SECRET = 'test_jwt_secret_key';
process.env.JWT_EXPIRES_IN = '1h';

require('dotenv').config({ path: '.env.test' });

console.log('Testing environment initialized');
