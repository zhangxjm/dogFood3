let mockQueryResult = [[]];
let shouldThrow = false;
let errorMessage = 'Database error';
let nextResults = [];

const getNextResult = () => {
  if (nextResults.length > 0) {
    return nextResults.shift();
  }
  if (shouldThrow) {
    return Promise.reject(new Error(errorMessage));
  }
  return Promise.resolve(mockQueryResult);
};

const mockQuery = jest.fn().mockImplementation(getNextResult);

const pool = {
  query: mockQuery
};

module.exports = pool;

module.exports.__setMockResult = (result) => {
  mockQueryResult = result;
  nextResults = [];
  shouldThrow = false;
};

module.exports.__setNextResults = (results) => {
  nextResults = [...results];
  shouldThrow = false;
};

module.exports.__setShouldThrow = (message) => {
  shouldThrow = true;
  nextResults = [];
  errorMessage = message || 'Database error';
};

module.exports.__reset = () => {
  mockQueryResult = [[]];
  nextResults = [];
  shouldThrow = false;
  mockQuery.mockClear();
};
