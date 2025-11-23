import { useState, useEffect } from 'react';
import { useRouter } from 'next/router';
import { userAPI, paymentAPI } from '../utils/api';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { ArrowLeft, Wallet, Plus, History, CreditCard } from 'lucide-react';

interface User {
  walletBalance: number;
  name: string;
}

export default function WalletPage() {
  const [user, setUser] = useState<User | null>(null);
  const [topupAmount, setTopupAmount] = useState(100);
  const [loading, setLoading] = useState(false);
  const router = useRouter();

  useEffect(() => {
    loadUserProfile();
  }, []);

  const loadUserProfile = async () => {
    try {
      const response = await userAPI.getProfile();
      setUser(response.data);
    } catch (error) {
      toast.error('Failed to load profile');
      router.push('/login');
    }
  };

  const addMoney = async () => {
    if (topupAmount < 10) {
      toast.error('Minimum topup amount is ₹10');
      return;
    }

    setLoading(true);
    try {
      const response = await paymentAPI.createWalletOrder(topupAmount);
      const { orderId, keyId } = response.data;
      
      const options = {
        key: keyId,
        amount: topupAmount * 100,
        currency: 'INR',
        name: 'Gaming Platform',
        description: 'Wallet Topup',
        order_id: orderId,
        handler: async (response: any) => {
          try {
            await paymentAPI.verifyPayment(orderId, response.razorpay_payment_id, response.razorpay_signature);
            toast.success(`₹${topupAmount} added to wallet!`);
            loadUserProfile();
          } catch (error) {
            toast.error('Payment verification failed');
          }
        },
        prefill: {
          name: user?.name || 'Player',
          email: 'player@example.com'
        },
        theme: {
          color: '#8B5CF6'
        }
      };
      
      const rzp = new (window as any).Razorpay(options);
      rzp.open();
    } catch (error: any) {
      toast.error(error.response?.data?.error || 'Payment failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
      <Navbar />
      <div className="p-4">
        <div className="max-w-2xl mx-auto">
          <button
            onClick={() => router.push('/dashboard')}
            className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
            <span>Back to Dashboard</span>
          </button>

          <div className="gaming-card p-8 text-center mb-8">
            <div className="w-20 h-20 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-6">
              <Wallet className="w-10 h-10 text-white" />
            </div>
            
            <h1 className="text-4xl font-bold gaming-font text-glow mb-4">
              My Wallet
            </h1>
            
            <div className="text-6xl font-bold text-gaming-yellow mb-4">
              ₹{user?.walletBalance?.toFixed(2) || '0.00'}
            </div>
            
            <p className="text-gray-400">
              Available Balance
            </p>
          </div>

          <div className="gaming-card p-6 mb-6">
            <h2 className="text-xl font-semibold gaming-font mb-4 text-gaming-purple">Add Money</h2>
            
            <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mb-6">
              {[50, 100, 200, 500].map((amount) => (
                <button
                  key={amount}
                  onClick={() => setTopupAmount(amount)}
                  className={`p-3 rounded-lg border-2 transition-all ${
                    topupAmount === amount
                      ? 'border-gaming-yellow bg-gaming-yellow/20 text-gaming-yellow'
                      : 'border-white/20 bg-white/5 hover:border-gaming-yellow/50 text-white'
                  }`}
                >
                  <div className="font-bold">₹{amount}</div>
                </button>
              ))}
            </div>

            <div className="mb-6">
              <label className="block text-sm font-medium text-gray-300 mb-2">
                Custom Amount
              </label>
              <input
                type="number"
                min="10"
                value={topupAmount}
                onChange={(e) => setTopupAmount(Number(e.target.value))}
                className="w-full p-3 bg-white/10 border border-white/20 rounded-lg text-white placeholder-gray-400 focus:border-gaming-purple focus:outline-none"
                placeholder="Enter amount"
              />
            </div>

            <button
              onClick={addMoney}
              disabled={loading || topupAmount < 10}
              className="w-full gaming-button py-3 font-semibold gaming-font neon-glow disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <Plus className="w-5 h-5 inline mr-2" />
              {loading ? 'Processing...' : `Add ₹${topupAmount}`}
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <button
              onClick={() => router.push('/payment-history')}
              className="gaming-card p-6 text-center hover:bg-white/10 transition-colors"
            >
              <History className="w-8 h-8 text-gaming-blue mx-auto mb-2" />
              <h3 className="font-semibold">Payment History</h3>
              <p className="text-sm text-gray-400">View all transactions</p>
            </button>

            <button
              onClick={() => router.push('/game')}
              className="gaming-card p-6 text-center hover:bg-white/10 transition-colors"
            >
              <CreditCard className="w-8 h-8 text-gaming-green mx-auto mb-2" />
              <h3 className="font-semibold">Play Games</h3>
              <p className="text-sm text-gray-400">Use wallet balance</p>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}