const axios = require('axios');

async function testHrEndpoint() {
  try {
    // 1. Login as Admin
    const loginRes = await axios.post('http://localhost:8080/api/auth/login', {
      email: 'admin@enterprise.com',
      password: 'admin'
    });
    const token = loginRes.data.token;
    console.log("Logged in as Admin");

    // 2. Fetch HR applications
    const hrRes = await axios.get('http://localhost:8080/api/workflow/hr/applications', {
      headers: { Authorization: `Bearer ${token}` }
    });
    console.log("HR Applications Count:", hrRes.data.length);
    if (hrRes.data.length > 0) {
      console.log("First App:", hrRes.data[0].status);
    }
  } catch (error) {
    console.error("Error:", error.response ? error.response.data : error.message);
  }
}

testHrEndpoint();
