const http = require('http');

function makeRequest(options, body = null) {
  return new Promise((resolve, reject) => {
    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => {
        data += chunk;
      });
      res.on('end', () => {
        try {
          resolve({
            statusCode: res.statusCode,
            headers: res.headers,
            body: data ? JSON.parse(data) : null
          });
        } catch (e) {
          resolve({
            statusCode: res.statusCode,
            headers: res.headers,
            body: data,
            parseError: e.message
          });
        }
      });
    });
    
    req.on('error', (e) => {
      reject(e);
    });
    
    if (body) {
      req.write(JSON.stringify(body));
    }
    
    req.end();
  });
}

async function testAPI() {
  const baseOptions = {
    hostname: 'localhost',
    port: 3004,
    headers: {
      'Content-Type': 'application/json'
    }
  };

  console.log('=== 后端API测试 ===\n');

  // 测试1: 健康检查 (应该是公开的)
  console.log('测试1: GET /api/health');
  try {
    const result = await makeRequest({
      ...baseOptions,
      path: '/api/health',
      method: 'GET'
    });
    console.log('  状态码:', result.statusCode);
    console.log('  响应:', JSON.stringify(result.body, null, 2));
  } catch (e) {
    console.log('  ❌ 错误:', e.message);
  }
  console.log('');

  // 测试2: 分类列表 (应该是公开的，不需要认证)
  console.log('测试2: GET /api/categories');
  try {
    const result = await makeRequest({
      ...baseOptions,
      path: '/api/categories',
      method: 'GET'
    });
    console.log('  状态码:', result.statusCode);
    console.log('  响应:', JSON.stringify(result.body, null, 2));
  } catch (e) {
    console.log('  ❌ 错误:', e.message);
  }
  console.log('');

  // 测试3: 登录接口
  console.log('测试3: POST /api/auth/login (admin账户)');
  try {
    const result = await makeRequest({
      ...baseOptions,
      path: '/api/auth/login',
      method: 'POST'
    }, {
      username: 'admin',
      password: 'admin123'
    });
    console.log('  状态码:', result.statusCode);
    console.log('  响应:', JSON.stringify(result.body, null, 2));
    
    // 保存token用于后续测试
    if (result.body?.token) {
      console.log('\n  ✅ 登录成功，获取到Token');
      const token = result.body.token;
      
      // 测试4: 使用token获取订单列表
      console.log('\n测试4: GET /api/orders (需要认证)');
      try {
        const ordersResult = await makeRequest({
          ...baseOptions,
          path: '/api/orders',
          method: 'GET',
          headers: {
            ...baseOptions.headers,
            'Authorization': `Bearer ${token}`
          }
        });
        console.log('  状态码:', ordersResult.statusCode);
        console.log('  响应:', JSON.stringify(ordersResult.body, null, 2));
      } catch (e) {
        console.log('  ❌ 错误:', e.message);
      }
    }
  } catch (e) {
    console.log('  ❌ 错误:', e.message);
  }

  console.log('\n=== 测试完成 ===');
}

testAPI().catch(console.error);
