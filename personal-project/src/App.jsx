import { useState, useEffect } from 'react'
import './App.css'
import { BrowserRouter, Link, Route, Routes } from 'react-router'
import BoardList from './components/BoardList'
import BoardDetail from './components/BoardDetail'
import MemberJoin from './components/MemberJoin'
import LoginModal from './components/LoginModal'
import BoardWrite from './components/BoardWrite'
import AdminDeletedList from './components/AdminDeletedList'
import AdminDeletedCommentList from './components/AdminDeletedCommentList'
import CategoryManageModal from './components/CategoryManageModal'
import MyPage from './components/MyPage'
import AdminWithdrawList from './components/AdminWithdrawList'






// App.jsx
function App() {
  const [loginUser, setLoginUser] = useState(null)
  const [authLoading, setAuthLoading] = useState(true)
  const [isLoginOpen, setIsLoginOpen] = useState(false)
  const [isCategoryOpen, setIsCategoryOpen] = useState(false)

  useEffect(() => {
    fetch("/api/member/me")
      .then((res) => (res.ok ? res.json() : null))
      .then((data) => setLoginUser(data))
      .catch(() => setLoginUser(null))
      .finally(() => setAuthLoading(false))
  }, [])


  const handleLogout = async () => {
  try {
    await fetch("/api/member/logout", { method: "POST" });
  } finally {
    setLoginUser(null);   // 서버 세션 삭제 후 화면 상태도 초기화
  }
};


  return (
    <BrowserRouter>
      
      <nav className="navbar">
        <div className="navbar__inner">
          <div className="navbar__logo">커뮤니티</div>
          <ul className="navbar__menu">
            <li><Link to="/">게시판</Link></li>
            {loginUser?.memberRole === "ADMIN" && (
                <>
                    <li><Link to="/admin/boards/deleted">글 관리</Link></li>
                    <li><Link to="/admin/comments/deleted">댓글 관리</Link></li>
                    <li><Link to="/admin/members/withdraw">회원 관리</Link></li>
                    <li><button type="button" className="btn btn-ghost" onClick={() => setIsCategoryOpen(true)}>카테고리 관리</button></li>
                </>
            )}
        </ul>
          <div className="navbar__auth">
            { !loginUser &&<Link to="/join" className='btn btn-ghost'>회원가입</Link>}
            {!loginUser && <button className="btn btn-ghost" onClick={() => setIsLoginOpen(true)}>로그인</button>}
            
            
            <div>
            {!loginUser ? (
                <span className="navbar__menu">로그인이 필요합니다.</span>
                
                
                
            ) : (
                <div>
                    <span>{loginUser.memberNickname}님, 환영합니다.</span>
                    <Link to="/mypage" className="btn btn-ghost">마이페이지</Link>
                    <button className="btn btn-ghost" onClick={handleLogout}>로그아웃</button>
                </div>
            )}
            
        
            </div>
        </div>
       
        </div>
        
      </nav>

      <Routes>
        <Route path= "/" element={<BoardList loginUser={loginUser}onRequireLogin={() => setIsLoginOpen(true)}/> }
    />
        <Route path="/join" element={<MemberJoin />} />
        <Route path="/board/:boardId" element={<BoardDetail loginUser={loginUser} onRequireLogin={() => setIsLoginOpen(true)} />} />
        <Route path="/admin/boards/deleted" element={<AdminDeletedList />} />
        <Route path="/admin/comments/deleted" element={<AdminDeletedCommentList />} />
        <Route path="/write" element={<BoardWrite/>} />
        <Route path="/mypage" element={<MyPage loginUser={loginUser} setLoginUser={setLoginUser} />} />
        <Route path="/admin/members/withdraw" element={<AdminWithdrawList loginUser={loginUser} />} />
        <Route path="/board/:boardId/edit" element={<BoardWrite loginUser={loginUser} />} />
      </Routes>

      {isLoginOpen && (
          <LoginModal
              onClose={() => setIsLoginOpen(false)}
              onLoginSuccess={(user) => setLoginUser(user)}
          />
      )}
      {isCategoryOpen && <CategoryManageModal onClose={() => setIsCategoryOpen(false)} />}
    </BrowserRouter>
  )
}

export default App