import React from 'react';
import { useRouter } from 'next/router';
import { ArrowLeft, Shield, Eye, Lock, Database } from 'lucide-react';

const PrivacyPage: React.FC = () => {
  const router = useRouter();

  const sections = [
    {
      icon: <Database className="w-6 h-6 text-gaming-blue" />,
      title: "Information We Collect",
      content: [
        "Account information (name, email, username)",
        "Game statistics and performance data",
        "Device information and IP address",
        "Usage patterns and preferences"
      ]
    },
    {
      icon: <Eye className="w-6 h-6 text-gaming-purple" />,
      title: "How We Use Your Information",
      content: [
        "Provide and improve our gaming services",
        "Personalize your gaming experience",
        "Communicate important updates",
        "Ensure platform security and prevent fraud"
      ]
    },
    {
      icon: <Lock className="w-6 h-6 text-gaming-green" />,
      title: "Data Protection",
      content: [
        "Industry-standard encryption for all data",
        "Secure servers with regular security audits",
        "Limited access to personal information",
        "Regular data backups and recovery procedures"
      ]
    },
    {
      icon: <Shield className="w-6 h-6 text-gaming-yellow" />,
      title: "Your Rights",
      content: [
        "Access and download your personal data",
        "Request correction of inaccurate information",
        "Delete your account and associated data",
        "Opt-out of marketing communications"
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
            <h1 className="text-3xl font-bold gaming-font text-glow mb-4">Privacy Policy</h1>
            <p className="text-gray-400">Last updated: January 2024</p>
          </div>

          <div className="gaming-card p-6 mb-8">
            <p className="text-gray-300 leading-relaxed">
              At Gaming Platform, we take your privacy seriously. This policy explains how we collect, 
              use, and protect your personal information when you use our gaming services. By using our 
              platform, you agree to the practices described in this policy.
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
                      <span className="w-2 h-2 bg-gaming-purple rounded-full mt-2 flex-shrink-0"></span>
                      <span>{item}</span>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>

          <div className="gaming-card p-6 mt-8">
            <h2 className="text-xl font-bold gaming-font mb-4 text-gaming-blue">Contact Us</h2>
            <p className="text-gray-300 mb-4">
              If you have any questions about this Privacy Policy or our data practices, please contact us:
            </p>
            <div className="space-y-2 text-gray-400">
              <p>Email: privacy@gamingplatform.com</p>
              <p>Address: 123 Gaming Street, Tech City, TC 12345</p>
              <p>Phone: +1 (555) 123-4567</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PrivacyPage;