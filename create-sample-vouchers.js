// Sample vouchers for testing
const sampleVouchers = [
  {
    code: "WELCOME50",
    amount: 50,
    type: "FIXED",
    expiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000), // 30 days
    usageLimit: 100
  },
  {
    code: "BONUS100",
    amount: 100,
    type: "FIXED", 
    expiresAt: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000), // 7 days
    usageLimit: 50
  },
  {
    code: "DOUBLE20",
    amount: 20,
    type: "PERCENTAGE",
    expiresAt: new Date(Date.now() + 15 * 24 * 60 * 60 * 1000), // 15 days
    usageLimit: 25
  }
];

console.log('Sample Voucher Codes:');
console.log('WELCOME50 - ₹50 fixed bonus');
console.log('BONUS100 - ₹100 fixed bonus');
console.log('DOUBLE20 - 20% of current balance bonus');
console.log('');
console.log('Add these to MongoDB vouchers collection manually or via admin panel');
console.log('');
console.log('MongoDB Insert Commands:');
sampleVouchers.forEach(voucher => {
  console.log(`db.vouchers.insertOne(${JSON.stringify(voucher, null, 2)});`);
  console.log('');
});