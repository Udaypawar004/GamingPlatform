import { useRouter } from 'next/router';
import Navbar from '../../components/Navbar';
import PaymentHistory from '../../components/PaymentHistory';
import { ArrowLeft, Receipt } from 'lucide-react';

export default function PaymentHistoryPage() {
  const router = useRouter();

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
      <Navbar />
      <div className="p-4">
        <div className="max-w-4xl mx-auto">
          <button
            onClick={() => router.push('/wallet-v2')}
            className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
            <span>Back to Wallet</span>
          </button>

          <div className="gaming-card p-8 text-center mb-8">
            <div className="w-20 h-20 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-6">
              <Receipt className="w-10 h-10 text-white" />
            </div>
            
            <h1 className="text-4xl font-bold gaming-font text-glow mb-4">
              Payment History
            </h1>
            
            <p className="text-gray-400">
              Track all your payment transactions and deposits
            </p>
          </div>

          <PaymentHistory />
        </div>
      </div>
    </div>
  );
}