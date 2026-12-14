import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import "../css/BoardDetail.css";

function BoardDetail({ onRequireLogin }) {
    const { boardId } = useParams();
    const navigate = useNavigate();
    const [board, setBoard] = useState(null);
    const [notFound, setNotFound] = useState(false);
    const [showLoginToast, setShowLoginToast] = useState(false);
    

    useEffect(() => {
        setBoard(null);
        setNotFound(false);

        fetch(`/api/board/${boardId}`)
            .then((res) => {
                if (!res.ok) {
                    setNotFound(true);
                    return null;
                }
                return res.json();
            })
            .then((data) => {
                if (data) setBoard(data);
            })
            .catch(console.error);
    }, [boardId]);


    const handleVote = async (recsType) => {
        try {
            const res = await fetch(`/api/board/${boardId}/recs`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ recsType }),
            });

            if (res.status === 401) {
                setShowLoginToast(true);
                return;
            }
            if (res.status === 409) {
                alert(await res.text());
                return;
            }
            if (!res.ok) {
                alert("추천 처리에 실패했습니다.");
                return;
            }

            const updated = await fetch(`/api/board/${boardId}`).then((r) => r.json());
            setBoard(updated);
        } catch (err) {
            console.error(err);
        }
    };

    useEffect(() => {
    if (!showLoginToast) return;
    const timer = setTimeout(() => setShowLoginToast(false), 3000);
    return () => clearTimeout(timer);
}, [showLoginToast]);

    if (notFound) return <p>존재하지 않는 게시글입니다.</p>;
    if (!board) return <p>불러오는 중...</p>;

    return (
        <div>
            {showLoginToast && <div className="toast">로그인이 필요합니다.</div>}

            <main className="board-container">
                {showLoginToast && (
                <div className="toast" role="status">
                    <span>로그인이 필요합니다.</span>
                    <button
                        className="toast__action"
                        onClick={() => {
                            setShowLoginToast(false);
                            onRequireLogin();   // App의 setIsLoginOpen(true)
                        }}
                    >
                        로그인
                    </button>
                </div>
)}
                <div className="board-card">
                    <div className="post-header">
                        <h1 className="post-header__title">{board.boardTitle}</h1>
                        <div className="post-meta">
                            <span className="post-meta__author">{board.memberNickname}</span>
                            <span className="post-meta__sep"></span>
                            <span>{board.boardDate}</span>
                            <span className="post-meta__sep"></span>
                            <span className="post-meta__views">조회 {board.boardHit}</span>
                        </div>
                    </div>

                    <div className="post-body">{board.boardContent}</div>

                        {board.imagePaths && board.imagePaths.length > 0 && (
                            <div className="post-images">
                                {board.imagePaths.map((path, idx) => (
                                    <img
                                        key={idx}
                                        src={path}
                                        alt={`첨부 이미지 ${idx + 1}`}
                                        className="post-image"
                                    />
                                ))}
                            </div>
)}

                    <div className="vote-box">
                        <button className="vote-btn vote-btn--like" onClick={() => handleVote("추천")}>
                            <span className="vote-btn__icon">👍</span>
                            <span className="vote-btn__count">추천 {board.boardRecs}</span>
                        </button>
                        <button className="vote-btn vote-btn--dislike" onClick={() => handleVote("비추천")}>
                            <span className="vote-btn__icon">👎</span>
                            <span className="vote-btn__count">비추천 {board.boardAntirecs}</span>
                        </button>
                    </div>

                    <div className="post-actions">
                        <div className="post-actions__group">
                            <button className="btn" onClick={() => navigate("/")}>목록으로</button>
                        </div>
                    </div>

                    <section className="comment-section">
                        <h2 className="comment-section__title">댓글 <span>5</span></h2>

                        <div className="comment-form">
                            <textarea className="comment-form__textarea" placeholder="로그인 후 댓글을 작성할 수 있습니다." disabled></textarea>
                            <div className="comment-form__footer">
                                <span className="comment-form__hint">로그인하면 댓글을 남길 수 있어요</span>
                                <button className="btn btn-primary">댓글 등록</button>
                            </div>
                        </div>

                        {/* 댓글 API 연결 전까지 샘플 유지 */}
                        <ul className="comment-list">
                            <li className="comment-item">
                                <div className="comment-item__avatar">백</div>
                                <div className="comment-item__body">
                                    <div className="comment-item__meta">
                                        <span className="comment-item__author">백엔드마스터</span>
                                        <span>2026.12.02 14:20</span>
                                        <button className="comment-item__reply-btn">답글</button>
                                    </div>
                                    <p className="comment-item__text">Context는 간단한 상태에는 충분하고, 상태가 많아지면 Zustand가 훨씬 편해요.</p>
                                </div>
                            </li>
                        </ul>
                    </section>
                </div>
            </main>
        </div>
    );
}

export default BoardDetail;