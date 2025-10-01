const axios = require('axios');

const API_BASE = 'http://localhost:8080';

async function testBackend() {
    try {
        console.log('Testing Gaming Platform Backend...\n');

        // Test 1: Register a user
        console.log('1. Testing user registration...');
        const registerResponse = await axios.post(`${API_BASE}/api/auth/register`, {
            name: 'Test User',
            email: 'test@example.com',
            password: 'password123'
        });
        console.log('✓ Registration successful');
        const token = registerResponse.data.token;

        // Test 2: Get user profile
        console.log('2. Testing user profile...');
        const profileResponse = await axios.get(`${API_BASE}/api/user/profile`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        console.log('✓ Profile retrieved:', profileResponse.data);

        // Test 3: Play a game
        console.log('3. Testing game play...');
        const gameResponse = await axios.post(`${API_BASE}/api/game/play`, {
            betAmount: 0, // Free attempt
            targetTime: 5.00,
            actualTime: 5.02
        }, {
            headers: { Authorization: `Bearer ${token}` }
        });
        console.log('✓ Game played:', gameResponse.data);

        // Test 4: Get game history
        console.log('4. Testing game history...');
        const historyResponse = await axios.get(`${API_BASE}/api/game/history`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        console.log('✓ Game history:', historyResponse.data.length, 'games');

        // Test 5: Get leaderboard
        console.log('5. Testing leaderboard...');
        const leaderboardResponse = await axios.get(`${API_BASE}/api/game/leaderboard`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        console.log('✓ Leaderboard:', leaderboardResponse.data.length, 'entries');

        // Test 6: Get achievements
        console.log('6. Testing achievements...');
        const achievementsResponse = await axios.get(`${API_BASE}/api/achievements`, {
            headers: { Authorization: `Bearer ${token}` }
        });
        console.log('✓ Achievements:', achievementsResponse.data.length, 'achievements');

        console.log('\n✅ All tests passed! Backend is working correctly.');

    } catch (error) {
        console.error('❌ Test failed:', error.response?.data || error.message);
    }
}

testBackend();