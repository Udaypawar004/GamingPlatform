import React from 'react';
import { useRouter } from 'next/router';
import { ArrowLeft, FileText, AlertTriangle, Users, Coins } from 'lucide-react';

const TermsPage: React.FC = () => {
  const router = useRouter();

  const sections = [
    {
      icon: <Users className="w-6 h-6 text-gaming-blue" />,
      title: "User Accounts",
      content: [
        "You must be 13 years or older to create an account",
        "Provide accurate and complete information",
        "Keep your account credentials secure",
        "You are responsible for all activities under your account"
      ]
    },
    {
      icon: <Coins className="w-6 h-6 text-gaming-yellow" />,
      title: "Virtual Currency",
      content: [
        "Coins are virtual currency with no real-world value",
        "Coins cannot be exchanged for real money",
        "We reserve the right to adjust coin balances for fairness",
        "Unused coins may expire after extended inactivity"
      ]
    },
    {
      icon: <AlertTriangle className="w-6 h-6 text-gaming-purple" />,
      title: "Prohibited Activities",
      content: [
        "Cheating, hacking, or exploiting game mechanics",
        "Creating multiple accounts to gain unfair advantages",
        "Harassment or inappropriate behavior toward other users",
        "Attempting to reverse engineer or modify our software"
      ]
    },
    {
      icon: <FileText className="w-6 h-6 text-gaming-green" />,
      title: "Intellectual Property",
      content: [
        "All game content and software is owned by Gaming Platform",
        "You may not copy, distribute, or modify our content",
        "User-generated content may be used by us for promotional purposes",
        "Respect third-party intellectual property rights"
      ]
    }
  ];

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
      <div className="max-w-4xl mx-auto">
        <button
          onClick={() => router.back()}
          className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
        >
          <ArrowLeft className="w-5 h-5" />
          <span>Back</span>
        </button>

        <div className="gaming-card p-8">
          <div className="text-center mb-8">
            <h1 className="text-3xl font-bold gaming-font text-glow mb-4">Terms of Service</h1>
            <p className="text-gray-400">Last updated: January 2024</p>
          </div>

          <div className="gaming-card p-6 mb-8">
            <p className="text-gray-300 leading-relaxed">
              Welcome to Gaming Platform! These Terms of Service govern your use of our gaming platform 
              and services. By accessing or using our platform, you agree to be bound by these terms. 
              Please read them carefully before using our services.
            </p>
          </div>

          <div className="space-y-8">
            {sections.map((section, index) => (
              <div key={index} className="gaming-card p-6">
                <div className="flex items-center space-x-3 mb-4">
                  {section.icon}
                  <h2 className="text-xl font-bold gaming-font">{section.title}</h2>
                </div>
                <ul className="space-y-2">
                  {section.content.map((item, itemIndex) => (
                    <li key={itemIndex} className="flex items-start space-x-2 text-gray-300">
                      <span className="w-2 h-2 bg-gaming-blue rounded-full mt-2 flex-shrink-0"></span>
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>

          <div className="gaming-card p-6 mt-8">
            <h2 className="text-xl font-bold gaming-font mb-4 text-gaming-purple">Limitation of Liability</h2>
            <p className="text-gray-300 mb-4">
              Gaming Platform provides services "as is" without warranties. We are not liable for any 
              indirect, incidental, or consequential damages arising from your use of our platform.
            </p>
          </div>

          <div className="gaming-card p-6 mt-8">
            <h2 className="text-xl font-bold gaming-font mb-4 text-gaming-yellow">Changes to Terms</h2>
            <p className="text-gray-300 mb-4">
              We may update these terms from time to time. Continued use of our platform after changes 
              constitutes acceptance of the new terms. We will notify users of significant changes.
            </p>
          </div>

          <div className="gaming-card p-6 mt-8">
            <h2 className="text-xl font-bold gaming-font mb-4 text-gaming-green">Contact Information</h2>
            <p className="text-gray-300 mb-4">
              Questions about these Terms of Service? Contact us:
            </p>
            <div className="space-y-2 text-gray-400">
              <p>Email: legal@gamingplatform.com</p>
              <p>Address: 123 Gaming Street, Tech City, TC 12345</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TermsPage;