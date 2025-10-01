// Test script for timing-based reward system
function calculateRewardByTiming(betAmount, timeDifference) {
    if (betAmount === 0) return 0;
    
    // Perfect timing (within 0.1s): 150% bonus
    if (timeDifference <= 0.1) return betAmount * 2.5;
    
    // Excellent timing (within 0.2s): 100% bonus  
    if (timeDifference <= 0.2) return betAmount * 2.0;
    
    // Good timing (within 0.3s): 80% bonus
    if (timeDifference <= 0.3) return betAmount * 1.8;
    
    // Acceptable timing (within 0.4s): 30% bonus
    if (timeDifference <= 0.4) return betAmount * 1.3;
    
    // Outside tolerance: no reward
    return 0;
}

// Test cases
console.log('=== Timing-Based Reward System Test ===');
console.log('Bet Amount: ₹100');
console.log('');

const testCases = [
    { diff: 0.05, desc: 'Perfect timing (0.05s)' },
    { diff: 0.15, desc: 'Excellent timing (0.15s)' },
    { diff: 0.25, desc: 'Good timing (0.25s)' },
    { diff: 0.35, desc: 'Acceptable timing (0.35s)' },
    { diff: 0.45, desc: 'Outside tolerance (0.45s)' },
    { diff: 0.8, desc: 'Way off (0.8s)' }
];

testCases.forEach(test => {
    const reward = calculateRewardByTiming(100, test.diff);
    const profit = reward - 100;
    console.log(`${test.desc}: ₹${reward} (${profit >= 0 ? '+' : ''}₹${profit})`);
});

console.log('');
console.log('=== Tolerance Range: ±0.4 seconds ===');
console.log('Perfect: ≤0.1s → 150% bonus (₹250 total)');
console.log('Excellent: ≤0.2s → 100% bonus (₹200 total)');
console.log('Good: ≤0.3s → 80% bonus (₹180 total)');
console.log('Acceptable: ≤0.4s → 30% bonus (₹130 total)');
console.log('Outside: >0.4s → No reward (₹0 total)');