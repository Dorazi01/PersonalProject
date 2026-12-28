import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router";
import "../css/BoardList.css";
import MemberInfoModal from "./MemberInfoModal";

const PAGE_BLOCK = 5;   // 한 번에 보여줄 페이지 번호 개수

function BoardList({ loginUser, onRequireLogin }) {
    const navigate = useNavigate();
    const [boards, setBoards] = useState([]);
    const [searchType, setSearchType] = useState("제목+내용");
    const [keyword, setKeyword] = useState("");     // 입력 중인 값
    const [appliedKeyword, setAppliedKeyword] = useState("");  // 실제 조회에 쓰는 값
    const [appliedType, setAppliedType] = useState("제목+내용");
    const [size, setSize] = useState(10);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [categories, setCategories] = useState([]);   // 카테고리 목록 (칩 버튼용)
    const [appliedCategoryId, setAppliedCategoryId] = useState(0);  // 0이면 전체

    const [memberModalId, setMemberModalId] = useState(null);
    //멤버 모달

    // 카테고리 목록 불러오기
    useEffect(() => {
        fetch("/api/board/categories")
            .then((res) => res.json())
            .then((data) => setCategories(Array.isArray(data) ? data : []))
            .catch(console.error);
    }, []);

    // 검색 조건, 페이지, 개수, 카테고리를 모두 반영해 조회
    useEffect(() => {
        const params = new URLSearchParams({
            type: appliedType,
            keyword: appliedKeyword,
            page: String(page),
            size: String(size),
            categoryId: String(appliedCategoryId),
        });
        fetch(`/api/board/search?${params.toString()}`)
            .then((res) => res.json())
            .then((data) => {
                setBoards(Array.isArray(data.boards) ? data.boards : []);
                setTotalPages(Math.max(data.totalPages ?? 1, 1));
            })
            .catch(console.error);
    }, [appliedType, appliedKeyword, page, size, appliedCategoryId]);

    const handleWrite = () => {
        if (!loginUser) {
            onRequireLogin();
            return;
        }
        navigate("/write");
    };

    // 검색 버튼 또는 Enter: 검색 조건을 적용하고 1페이지로
    const handleSearch = () => {
        setAppliedType(searchType);
        setAppliedKeyword(keyword.trim());
        setPage(1);
    };

    const handleKeyDown = (e) => {
        if (e.key === "Enter") handleSearch();
    };

    // 개수 변경: 1페이지로 되돌림
    const handleSizeChange = (e) => {
        setSize(Number(e.target.value));
        setPage(1);
    };

    // 카테고리 칩 클릭: 해당 카테고리를 적용하고 1페이지로
    const handleCategoryClick = (categoryId) => {
        setAppliedCategoryId(categoryId);
        setPage(1);
    };

    // 현재 페이지가 속한 블록의 시작/끝 번호
    const blockStart = Math.floor((page - 1) / PAGE_BLOCK) * PAGE_BLOCK + 1;
    const blockEnd = Math.min(blockStart + PAGE_BLOCK - 1, totalPages);
    const pageNumbers = [];
    for (let i = blockStart; i <= blockEnd; i++) pageNumbers.push(i);

    return (
        <div>
            <main className="board-container">
                <div className="board-card">
                    <h1 className="board-title">게시판</h1>

                    <div className="list-toolbar">
                        <div className="list-toolbar__left">
                            <select
                                className="page-size-select"
                                value={size}
                                onChange={handleSizeChange}
                            >
                                <option value={10}>10개씩 보기</option>
                                <option value={20}>20개씩 보기</option>
                                <option value={30}>30개씩 보기</option>
                            </select>
                        </div>

                        {/* 카테고리 칩: 가로 나열, 넘치면 좌우 스크롤 */}
                        <div className="category-chip-wrap">
                            <button
                                type="button"
                                className={`category-chip${appliedCategoryId === 0 ? " is-active" : ""}`}
                                onClick={() => handleCategoryClick(0)}
                            >
                                전체
                            </button>
                            {categories.map((cat) => (
                                <button
                                    key={cat.categoryId}
                                    type="button"
                                    className={`category-chip${appliedCategoryId === cat.categoryId ? " is-active" : ""}`}
                                    onClick={() => handleCategoryClick(cat.categoryId)}
                                >
                                    {cat.categoryName}
                                </button>
                            ))}
                        </div>

                        <button className="btn btn-primary" onClick={handleWrite}>✏️ 글쓰기</button>
                    </div>

                    <table className="post-table">
                        <thead>
                            <tr>
                                <th className="col-no">번호</th>
                                <th className="col-no">글머리</th>
                                <th className="col-title">제목</th>
                                <th className="col-author">작성자</th>
                                <th className="col-date">날짜</th>
                                <th className="col-views">조회수</th>
                                <th className="col-likes">추천수</th>
                            </tr>
                        </thead>
                        <tbody>
                            {boards.length === 0 ? (
                                <tr>
                                    <td colSpan={6} className="empty-row">검색 결과가 없습니다.</td>
                                </tr>
                            ) : (
                                boards.map((b) => (
                                    <tr key={b.boardId}>
                                        <td>{b.boardId}</td>
                                        <td>{b.categoryName}</td>
                                        <td>
                                            <Link className="post-title" to={`/board/${b.boardId}`}>{b.boardTitle}</Link>
                                        </td>
                                        <td><button type="button" className="nickname-btn" onClick={() => setMemberModalId(b.memberId)}>{b.memberNickname}</button></td>
                                        <td>{b.boardDate}</td>
                                        <td>{b.boardHit}</td>
                                        <td className="likes-count">{b.boardRecs}</td>
                                    </tr>
                                ))
                            )}
                        </tbody>
                    </table>

                    <div className="pagination">
                        <button
                            className="pagination__btn"
                            disabled={page === 1}
                            onClick={() => setPage(blockStart - 1)}
                        >
                            ‹ 이전
                        </button>

                        {pageNumbers.map((num) => (
                            <button
                                key={num}
                                className={`pagination__num${num === page ? " is-active" : ""}`}
                                onClick={() => setPage(num)}
                            >
                                {num}
                            </button>
                        ))}

                        <button
                            className="pagination__btn"
                            disabled={blockEnd >= totalPages}
                            onClick={() => setPage(blockEnd + 1)}
                        >
                            다음 ›
                        </button>
                    </div>

                    <div className="search-bar">
                        <select
                            className="search-select"
                            value={searchType}
                            onChange={(e) => setSearchType(e.target.value)}
                        >
                            <option>제목+내용</option>
                            <option>작성자</option>
                        </select>
                        <input
                            className="search-input"
                            type="text"
                            value={keyword}
                            onChange={(e) => setKeyword(e.target.value)}
                            onKeyDown={handleKeyDown}
                            placeholder="검색어를 입력하세요"
                        />
                        <button className="btn btn-primary" onClick={handleSearch}>🔍 검색</button>
                    </div>
                    
                </div>
                    {memberModalId && (
                    <MemberInfoModal
                        memberId={memberModalId}
                        loginUser={loginUser}
                        onClose={() => setMemberModalId(null)}
                    />
                )}
            </main>
        </div>
    );
}

export default BoardList;