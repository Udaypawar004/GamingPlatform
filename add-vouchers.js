const axios = require('axios');

async function addSampleVouchers() {
  try {
    const response = await axios.post('http://localhost:8080/api/admin/create-sample-vouchers');
    console.log('✅ Sample vouchers added successfully!');
    console.log('Available voucher codes:');
    console.log('- WELCOME50 (₹50 fixed bonus)');
    console.log('- BONUS100 (₹100 fixed bonus)');
    console.log('- DOUBLE20 (20% of balance bonus)');
  } catch (error) {
    console.error('❌ Failed to add vouchers:', error.message);
    console.log('Make sure your backend server is running on port 8080');
  }
}

addSampleVouchers();