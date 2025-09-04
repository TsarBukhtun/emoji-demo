import React, { useState, useEffect, useRef } from 'react';
import { Input, Button, Card, Row, Col, Typography, Space, Tag, Tooltip, message } from 'antd';
import { SearchOutlined, ArrowLeftOutlined, LoginOutlined } from '@ant-design/icons';
import { Emoji } from '../types/emoji';
import twemoji from 'twemoji';

const { Title, Text } = Typography;

interface SearchPageProps {
  onBackToWelcome: () => void;
}

const SearchPage: React.FC<SearchPageProps> = ({ onBackToWelcome }) => {
  const [searchTerm, setSearchTerm] = useState<string>('');
  const [selectedCategory, setSelectedCategory] = useState<string>('all');
  const [filteredEmojis, setFilteredEmojis] = useState<Emoji[]>([]);
  const [categories, setCategories] = useState<string[]>(['all']);
  const [selectedGroup, setSelectedGroup] = useState<string>('all');
  const [nickname, setNickname] = useState<string | null>(null);
  const categoryScrollerRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    const loadMeta = async () => {
      try {
        const [catRes] = await Promise.all([
          fetch('http://localhost:8080/public/api/emojiCategories'),
        ]);
        const [catData] = await Promise.all([
          catRes.json(),
        ]);
        const parsedCategories = (catData as string[]).filter(Boolean) as string[];
        setCategories(['all', ...parsedCategories]);
      } catch (e) {
        setCategories(['all']);
      }
    };
    loadMeta();
  }, []);


  useEffect(() => {
    const controller = new AbortController();
    const timeout = setTimeout(async () => {
      try {
        const parts: string[] = [];
        if (searchTerm.trim()) parts.push(`search=${encodeURIComponent(searchTerm.trim())}`);
        if (selectedCategory !== 'all') parts.push(`category=${encodeURIComponent(selectedCategory)}`);
        if (selectedGroup !== 'all') parts.push(`group=${encodeURIComponent(selectedGroup)}`);
        const qs = parts.length ? `?${parts.join('&')}` : '';
        const url = `http://localhost:8080/public/api/search${qs}`;
        const res = await fetch(url, { signal: controller.signal });
        if (!res.ok) throw new Error('Failed to fetch emojis');
        const data = (await res.json()) as Emoji[];
        setFilteredEmojis(Array.isArray(data) ? data : []);
      } catch (err) {
        if ((err as any).name !== 'AbortError') {
          setFilteredEmojis([]);
        }
      }
    }, 300);
    return () => {
      controller.abort();
      clearTimeout(timeout);
    };
  }, [searchTerm, selectedCategory, selectedGroup]);



  const handleCategoryClick = (category: string): void => {
    setSelectedCategory(category);
    setSearchTerm('');
  };

  const handleGroupClick = (group: string): void => {
    setSelectedGroup(group);
    setSearchTerm('');
  };

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>): void => {
    setSearchTerm(e.target.value);
  };

  return (
    <div style={{ padding: '20px', width: '100%', minHeight: '100vh' }}>
      <Card style={{ background: 'transparent', border: 'none', boxShadow: 'none' }} bodyStyle={{ padding: 0 }}>
        <Space direction="vertical" size="large" style={{ width: '100%' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
              <Title level={2} style={{ margin: 0, color: '#fff' }}>
                🔍 Emoji Search {nickname ? `• ${nickname}` : ''}
              </Title>
              <Button 
                type="default" 
                shape="circle" 
                icon={<LoginOutlined />} 
                aria-label="Login"
                onClick={async () => {
                  try {
                    await fetch('http://localhost:8080/api/me', {
                      method: 'GET',
                      redirect: 'manual' as RequestRedirect,
                    }).then(async res => {
                      if (res.status === 200) {
                        const data = await res.json();
                        setNickname(data?.nickname ?? data?.name ?? 'Me');
                      } else if (res.status === 302) {
                        const location = res.headers.get('Location');
                        if (location) {
                          window.location.href = location;
                        } else {
                          window.location.reload();
                        }
                      } else {
                        message.warning('Not authenticated');
                      }
                    });
                  } catch (e) {
                    message.error('Login check failed');
                  }
                }}
              />
            </div>
            <Button 
              type="primary" 
              icon={<ArrowLeftOutlined />} 
              onClick={onBackToWelcome}
            >
              Back to Welcome
            </Button>
          </div>

          <Input
            size="large"
            placeholder="Search emojis by name or keywords..."
            prefix={<SearchOutlined />}
            value={searchTerm}
            onChange={handleSearchChange}
            style={{ borderRadius: '25px' }}
            allowClear
          />

          <div style={{ display: 'grid', rowGap: '12px' }}>
            <Row align="middle" gutter={8} wrap={false}>
              <Col flex="120px">
                <Text strong style={{ color: '#fff', whiteSpace: 'nowrap' }}>Categories:</Text>
              </Col>
              <Col flex="auto">
                <div
                  ref={categoryScrollerRef}
                  style={{ display: 'flex', gap: '8px', overflowX: 'auto', paddingBottom: '4px' }}
                >
                  <Space wrap>
                    {categories.map(category => (
                      <Button
                        key={category}
                        type={selectedCategory === category ? 'primary' : 'default'}
                        size="small"
                        ghost={selectedCategory !== category}
                        onClick={() => handleCategoryClick(category)}
                        style={{ borderRadius: '16px' }}
                      >
                        {category.charAt(0).toUpperCase() + category.slice(1)}
                      </Button>
                    ))}
                  </Space>
                </div>
              </Col>
            </Row>
          </div>

          <div>
            <Text type="secondary" style={{ color: '#eaeaea' }}>
              Found {filteredEmojis?.length ?? 0} emoji{(filteredEmojis?.length ?? 0) !== 1 ? 's' : ''}
            </Text>
          </div>

          {(filteredEmojis?.length ?? 0) > 0 ? (
            <Row gutter={[16, 16]}>
              {filteredEmojis!.map((emoji: Emoji, index: number) => (
                <Col xs={12} sm={8} md={6} lg={4} xl={3} key={index}>
                  <Tooltip title={`${emoji.name} • ${emoji.category}`}>
                    <div 
                      onClick={async () => {
                        try {
                          await navigator.clipboard.writeText(emoji.uniCodes[0]);
                          message.success('Copied to clipboard');
                        } catch (e) {
                          message.error('Failed to copy');
                        }
                      }}
                      style={{ fontSize: '10em', lineHeight: 1, cursor: 'pointer' }}
                      role="button"
                      aria-label={`Copy ${emoji.name}`}
                      tabIndex={0}
                      onKeyDown={async (e) => {
                        if (e.key === 'Enter' || e.key === ' ') {
                          try {
                            await navigator.clipboard.writeText(emoji.uniCodes[0]);
                            message.success('Copied to clipboard');
                          } catch (err) {
                            message.error('Failed to copy');
                          }
                        }
                      }}
                    >
                      <EmojiRenderer htmlCode={emoji.htmlCodes[0]} />
                    </div>
                  </Tooltip>
                </Col>
              ))}
            </Row>
          ) : (
            <div style={{ textAlign: 'center', padding: '40px' }}>
              <div style={{ fontSize: '3rem', marginBottom: '20px' }}>😕</div>
              <Title level={4}>No emojis found</Title>
              <Text type="secondary">
                Try a different search term or category!
              </Text>
            </div>
          )}
        </Space>
      </Card>
    </div>
  );
};

function EmojiRenderer({ htmlCode }: { htmlCode: string }) {
  // htmlCode can be "&#128512;" or a string containing emojis
  const parsedHtml = twemoji.parse(htmlCode, {
    folder: 'svg',
    ext: '.svg',
  });

  return <span dangerouslySetInnerHTML={{ __html: parsedHtml }} />;
}

export default SearchPage; 