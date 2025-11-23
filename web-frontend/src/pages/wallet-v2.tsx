import { useState, useEffect } from 'react';
import { useRouter } from 'next/router';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { ArrowLeft, Wallet, Plus, History, CreditCard, Lock, Coins, Gem, Gift } from 'lucide-react';

interface WalletBalance {
  balance_type: string;
  amount: number;
  amount_display: string;
}

interface WalletData {
  user_id: string;
  currency: string;
  balances: Record<string, WalletBalance>;
}

const BALANCE_ICONS = {
  real_money: CreditCard,
  coins: Coins,
  gems: Gem,
  bonus: Gift,
  locked: Lock
};

const BALANCE_COLORS = {
  real_money: 'text-green-400',
  coins: 'text-yellow-400',
  gems: 'text-blue-400',
  bonus: 'text-purple-400',
  locked: 'text-red-400'
};

export default function WalletV2() {
  const [walletData, setWalletData] = useState<WalletData | null>(null);
  const [loading, setLoading] = useState(true);
  const router = useRouter();

  useEffect(() => {
    loadWallet();
  }, []);

  const loadWallet = async () => {
    try {
      const response = await fetch('/api/wallet', {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        }
      });
      
      if (response.ok) {
        const data = await response.json();
        setWalletData(data);
      } else {
        toast.error('Failed to load wallet');
      }
    } catch (error) {
      toast.error('Failed to load wallet');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="gaming-loader"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
      <Navbar />
      <div className="p-4">
        <div className="max-w-4xl mx-auto">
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
              Multi-Balance Wallet
            </h1>
            
            <p className="text-gray-400">
              Manage all your gaming currencies in one place
            </p>
          </div>

          {/* Balance Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
            {walletData && Object.entries(walletData.balances).map(([type, balance]) => {
              const Icon = BALANCE_ICONS[type as keyof typeof BALANCE_ICONS] || Wallet;
              const colorClass = BALANCE_COLORS[type as keyof typeof BALANCE_COLORS] || 'text-white';
              
              return (
                <div key={type} className="gaming-card p-6">
                  <div className="flex items-center justify-between mb-4">
                    <Icon className={`w-8 h-8 ${colorClass}`} />
                    <span className="text-sm text-gray-400 uppercase">{type.replace('_', ' ')}</span>
                  </div>
                  
                  <div className={`text-3xl font-bold ${colorClass} mb-2`}>
                    {type === 'real_money' ? `₹${balance.amount_display}` : balance.amount_display}
                  </div>
                  
                  <div className="text-xs text-gray-500">
                    {balance.amount} {type === 'real_money' ? 'paise' : 'units'}
                  </div>
                </div>
              );
            })}
          </div>

          {/* Quick Actions */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <button
              onClick={() => router.push('/wallet/deposit')}
              className="gaming-card p-6 text-center hover:bg-white/10 transition-colors"
            >
              <Plus className="w-8 h-8 text-gaming-green mx-auto mb-2" />
              <h3 className="font-semibold">Add Money</h3>
              <p className="text-sm text-gray-400">Deposit to real money balance</p>
            </button>

            <button
              onClick={() => router.push('/wallet/payment-history')}
              className="gaming-card p-6 text-center hover:bg-white/10 transition-colors"
            >
              <History className="w-8 h-8 text-gaming-blue mx-auto mb-2" />
              <h3 className="font-semibold">Payment History</h3>
              <p className="text-sm text-gray-400">View all payment transactions</p>
            </button>

            <button
              onClick={() => router.push('/wallet/transfer')}
              className="gaming-card p-6 text-center hover:bg-white/10 transition-colors"
            >
              <CreditCard className="w-8 h-8 text-gaming-purple mx-auto mb-2" />
              <h3 className="font-semibold">Transfer</h3>
              <p className="text-sm text-gray-400">Convert between balance types</p>
            </button>
          </div>

          {/* Security Notice */}
          <div className="gaming-card p-6 border border-gaming-yellow/30 bg-gaming-yellow/5">
            <div className="flex items-start space-x-3">
              <Lock className="w-6 h-6 text-gaming-yellow mt-1" />
              <div>
                <h3 className="font-semibold text-gaming-yellow mb-2">Secure Wallet</h3>
                <p className="text-sm text-gray-300">
                  Your wallet is protected with bank-grade security. All transactions are encrypted and logged for audit purposes.
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}