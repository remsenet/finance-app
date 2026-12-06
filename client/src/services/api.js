const API_BASE_URL = process.env.REACT_APP_API_URL || '/api';

export const api = {
  // 포트폴리오 꾸러미 (Portfolio)
  getPortfolios: async () => {
    const res = await fetch(`${API_BASE_URL}/portfolios`);
    if (!res.ok) throw new Error('포트폴리오 목록을 불러오지 못했습니다.');
    return res.json();
  },
  updatePortfolioName: async (id, name) => {
    const res = await fetch(`${API_BASE_URL}/portfolios/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name }),
    });
    if (!res.ok) throw new Error('포트폴리오 이름을 변경하지 못했습니다.');
    return res.json();
  },

  // 자산 (Asset)
  getAssets: async (portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/assets?portfolioId=${portfolioId}`);
    if (!res.ok) throw new Error('자산 목록을 불러오지 못했습니다.');
    return res.json();
  },
  createAsset: async (data) => {
    const res = await fetch(`${API_BASE_URL}/assets`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) throw new Error('자산을 등록하지 못했습니다.');
    return res.json();
  },
  updateAsset: async (id, data) => {
    const res = await fetch(`${API_BASE_URL}/assets/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) throw new Error('자산을 수정하지 못했습니다.');
    return res.json();
  },
  deleteAsset: async (id) => {
    const res = await fetch(`${API_BASE_URL}/assets/${id}`, { method: 'DELETE' });
    if (!res.ok) throw new Error('자산을 삭제하지 못했습니다.');
    return true;
  },

  // 상세 원장 (Ledger)
  getLedger: async (portfolioId = 1, category) => {
    const params = new URLSearchParams({ portfolioId: String(portfolioId) });
    if (category && category !== '전체') {
      params.set('category', category);
    }
    const res = await fetch(`${API_BASE_URL}/ledger?${params.toString()}`);
    if (!res.ok) throw new Error('원장 거래 내역을 불러오지 못했습니다.');
    return res.json();
  },
  createLedger: async (data) => {
    const res = await fetch(`${API_BASE_URL}/ledger`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) throw new Error('원장 거래를 등록하지 못했습니다.');
    return res.json();
  },
  deleteLedger: async (id) => {
    const res = await fetch(`${API_BASE_URL}/ledger/${id}`, { method: 'DELETE' });
    if (!res.ok) throw new Error('원장 거래를 삭제하지 못했습니다.');
    return true;
  },

  // 금융 캘린더 (Calendar)
  getCalendar: async (portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/calendar?portfolioId=${portfolioId}`);
    if (!res.ok) throw new Error('캘린더 일정을 불러오지 못했습니다.');
    return res.json();
  },
  createCalendar: async (data) => {
    const res = await fetch(`${API_BASE_URL}/calendar`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) throw new Error('캘린더 일정을 등록하지 못했습니다.');
    return res.json();
  },
  deleteCalendar: async (id) => {
    const res = await fetch(`${API_BASE_URL}/calendar/${id}`, { method: 'DELETE' });
    if (!res.ok) throw new Error('캘린더 일정을 삭제하지 못했습니다.');
    return true;
  },

  // 리밸런싱 (Rebalancing)
  getRebalancing: async (portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/rebalancing?portfolioId=${portfolioId}`);
    if (!res.ok) throw new Error('리밸런싱 목표 비중을 불러오지 못했습니다.');
    return res.json();
  },
  updateRebalancing: async (targets, portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/rebalancing?portfolioId=${portfolioId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(targets),
    });
    if (!res.ok) throw new Error('리밸런싱 목표 비중을 저장하지 못했습니다.');
    return res.json();
  },

  // 목표 시뮬레이터 (Goals)
  getGoal: async (portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/goals?portfolioId=${portfolioId}`);
    if (!res.ok) throw new Error('목표 시뮬레이터 설정을 불러오지 못했습니다.');
    return res.json();
  },
  updateGoal: async (data, portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/goals?portfolioId=${portfolioId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) throw new Error('목표 시뮬레이터 설정을 저장하지 못했습니다.');
    return res.json();
  },

  // 기본 샘플 데이터 초기화 및 불러오기 (Seed)
  resetDefaultData: async (portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/seed/reset?portfolioId=${portfolioId}`, {
      method: 'POST',
    });
    if (!res.ok) throw new Error('기본 데이터를 불러오지 못했습니다.');
    return res.json();
  },

  // 선택 포트폴리오 데이터 전체 삭제
  clearAllData: async (portfolioId = 1) => {
    const res = await fetch(`${API_BASE_URL}/seed/clear?portfolioId=${portfolioId}`, {
      method: 'DELETE',
    });
    if (!res.ok) throw new Error('모든 데이터를 초기화하지 못했습니다.');
    return res.json();
  },
};
