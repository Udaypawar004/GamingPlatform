// MongoDB commands to insert sample vouchers
// Run these commands in MongoDB Compass or mongo shell

const vouchers = [
  {
    code: "WELCOME50",
    amount: 50,
    type: "FIXED",
    isActive: true,
    expiresAt: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000),
    createdAt: new Date(),
    usageLimit: 100,
    usedCount: 0
  },
  {
    code: "BONUS100", 
    amount: 100,
    type: "FIXED",
    isActive: true,
    expiresAt: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
    createdAt: new Date(),
    usageLimit: 50,
    usedCount: 0
  },
  {
    code: "DOUBLE20",
    amount: 20,
    type: "PERCENTAGE", 
    isActive: true,
    expiresAt: new Date(Date.now() + 15 * 24 * 60 * 60 * 1000),
    createdAt: new Date(),
    usageLimit: 25,
    usedCount: 0
  }
];

console.log('Copy and paste these commands in MongoDB Compass or mongo shell:');
console.log('');
console.log('use gaming_platform');
console.log('');

vouchers.forEach((voucher, index) => {
  console.log(`db.vouchers.insertOne(${JSON.stringify(voucher, null, 2)});`);
  if (index < vouchers.length - 1) console.log('');
});

console.log('');
console.log('After inserting, you can test with these codes:');
console.log('- WELCOME50');
console.log('- BONUS100'); 
console.log('- DOUBLE20');