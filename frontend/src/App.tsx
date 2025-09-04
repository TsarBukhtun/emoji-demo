import React, { useState } from 'react';
import WelcomePage from './components/WelcomePage';
import SearchPage from './components/SearchPage';
import './App.css';

type PageType = 'welcome' | 'search';

function App(): JSX.Element {
  const [currentPage, setCurrentPage] = useState<PageType>('welcome');

  const navigateToSearch = (): void => {
    setCurrentPage('search');
  };

  const navigateToWelcome = (): void => {
    setCurrentPage('welcome');
  };

  return (
    <div className="App">
      {currentPage === 'welcome' ? (
        <WelcomePage onGetStarted={navigateToSearch} />
      ) : (
        <SearchPage onBackToWelcome={navigateToWelcome} />
      )}
    </div>
  );
}

export default App; 