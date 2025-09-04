import React from 'react';
import { Button, Typography, Space } from 'antd';
import { RocketOutlined } from '@ant-design/icons';

const { Title, Paragraph } = Typography;

interface WelcomePageProps {
  onGetStarted: () => void;
}

const WelcomePage: React.FC<WelcomePageProps> = ({ onGetStarted }) => {
  // Random emojis for the welcome page
  const welcomeEmojis = ['😊', '🎉', '🚀', '⭐', '🎨'];

  return (
    <div style={{ 
      textAlign: 'center', 
      padding: '60px 20px', 
      color: 'white',
      minHeight: '100vh',
      display: 'flex',
      flexDirection: 'column',
      justifyContent: 'center',
      alignItems: 'center'
    }}>
      <Title level={1} style={{ color: 'white', fontSize: '3.5rem', marginBottom: '20px' }}>
        Welcome to Emoji World!
      </Title>
      <Paragraph style={{ fontSize: '1.5rem', marginBottom: '40px', opacity: 0.9 }}>
        Discover, search, and explore emojis
      </Paragraph>
      
      <Space size="large" style={{ margin: '40px 0' }}>
        {welcomeEmojis.map((emoji, index) => (
          <span 
            key={index} 
            className="welcome-emoji emoji-bounce"
            style={{ 
              animationDelay: `${index * 0.2}s`
            }}
          >
            {emoji}
          </span>
        ))}
      </Space>
      
      <Button 
        type="primary" 
        size="large" 
        onClick={onGetStarted}
        icon={<RocketOutlined />}
        style={{ 
          height: '50px', 
          padding: '0 30px',
          fontSize: '16px',
          borderRadius: '25px'
        }}
      >
        Get Started!
      </Button>
    </div>
  );
};

export default WelcomePage; 