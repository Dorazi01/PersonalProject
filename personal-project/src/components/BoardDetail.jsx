import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router";
import "../css/BoardDetail.css";
import MemberInfoModal from "./MemberInfoModal";


function BoardDetail({ loginUser, onRequireLogin }) {

    const { boardId } = useParams();
    const navigate = useNavigate();

    const [board, setBoard] = useState(null);
    const [notFound, setNotFound] = useState(false);
    const [showLoginToast, setShowLoginToast] = useState(false);

    const [comments, setComments] = useState([]);
    const [commentText, setCommentText] = useState("");
    const [replyTo, setReplyTo] = useState(null);     // 답글 대상 최상위 댓글 번호
    const [replyText, setReplyText] = useState("");
    const [commentError, setCommentError] = useState("");

    const [memberModalId, setMemberModalId] = useState(null);   // 회원 정보 모달 대상 회원 번호

    const loadBoard = () => {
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
    };

    const loadComments = () => {
        fetch(`/api/board/${boardId}/comments`)
            .then((res) => res.json())
            .then(setComments)
            .catch(console.error);
    };

    useEffect(() => {
        setBoard(null);
        setNotFound(false);
        loadBoard();
        loadComments();
    }, [boardId]);

    useEffect(() => {
        if (!showLoginToast) return;
        const timer = setTimeout(() => setShowLoginToast(false), 3000);
        return () => clearTimeout(timer);
    }, [showLoginToast]);


    // 게시글 삭제 (소프트 삭제)
    const handleDeleteBoard = async () => {
    if (!window.confirm("게시글을 삭제하시겠습니까?")) return;

    let reason = null;
    if (!isOwner) {
        reason = window.prompt("삭제 사유를 입력해 주세요.");
        if (reason === null) return;                 // 취소
        if (!reason.trim()) return alert("삭제 사유는 필수입니다.");
    }

    const res = await fetch(`/api/board/${boardId}`, {
        method: "DELETE",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ reason }),
    });
    if (res.status === 401) return setShowLoginToast(true);
    if (!res.ok) return alert(await res.text());
    alert("게시글이 삭제되었습니다.");
    navigate("/");
    };

    // 추천 / 비추천
    const handleVote = async (recsType) => {
        const res = await fetch(`/api/board/${boardId}/recs`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ recsType }),
        });
        if (res.status === 401) return setShowLoginToast(true);
        if (res.status === 409) return alert(await res.text());
        if (!res.ok) return alert("추천 처리에 실패했습니다.");
        loadBoard();
    };

    // 댓글 / 답글 등록 공통 처리
    const postComment = async (content, parentId) => {
        if (!loginUser) {
            setShowLoginToast(true);
            return false;
        }
        if (!content.trim()) {
            setCommentError("내용을 입력해 주세요.");
            return false;
        }
        const res = await fetch(`/api/board/${boardId}/comments`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ commentContent: content, parentId }),
        });
        if (res.status === 401) {
            setShowLoginToast(true);
            return false;
        }
        if (!res.ok) {
            setCommentError(await res.text());
            return false;
        }
        setCommentError("");
        loadComments();
        return true;
    };

    const handleCommentSubmit = async () => {
        if (await postComment(commentText, null)) setCommentText("");
    };

    const handleReplySubmit = async () => {
        if (await postComment(replyText, replyTo)) {
            setReplyText("");
            setReplyTo(null);
        }
    };

    //프론트 - 백엔드 매핑
    const handleDeleteComment = async (commentId, ownerId) => {
        if (!window.confirm("댓글을 삭제하시겠습니까?")) return;

        //현재 작성자인지 판단함
        const isOwnComment = loginUser && ownerId === loginUser.memberId;

        //삭제 사유 초기화
        let reason = null;

        //작성자가 아닌 경우는 어드민밖에 없음
        if (!isOwnComment) {
            reason = window.prompt("삭제 사유를 입력해 주세요.");
            if (reason === null) return;                 // 취소
            if (!reason.trim()) return alert("삭제 사유는 필수입니다.");
        }

        //api/board/comments/번호 메서드를 호출 : 이곳에서 댓글 삭제가 진행되며, 어드민의 경우 로그가 남음
        const res = await fetch(`/api/board/comments/${commentId}`, {
            method: "DELETE",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ reason }),
        });
        if (res.status === 401) return setShowLoginToast(true);
        if (!res.ok) return alert(await res.text());

        loadComments();
    };

    if (notFound) return <p>존재하지 않거나 삭제된 게시글입니다.</p>;
    if (!board) return <p>불러오는 중...</p>;

    // 최상위 댓글과 답글 분리
    const topComments = comments.filter((c) => c.parentId == null);
    const repliesOf = (id) => comments.filter((c) => c.parentId === id);

    // 본인 글이고 삭제되지 않은 글일 때 + 어드민만 삭제 버튼 노출
    const isAdmin = loginUser?.memberRole === "ADMIN";
    const isOwner = loginUser && board.memberId === loginUser.memberId;

    const canDeleteBoard = board.isDeleted === "N" && (isOwner || isAdmin);

    return (
        <div>
            {showLoginToast && (
                <div className="toast" role="status">
                    <span>로그인이 필요합니다.</span>
                    <button
                        className="toast__action"
                        onClick={() => {
                            setShowLoginToast(false);
                            onRequireLogin();
                        }}
                    >
                        로그인
                    </button>
                </div>
            )}

            <main className="board-container">
                <div className="board-card">
                    <div className="post-header">
                        <span className="category-badge">[{board.categoryName}]</span>
                        <h1 className="post-header__title">{board.boardTitle}</h1>
                        <div className="post-meta">
                            <button
                                type="button"
                                className="nickname-btn"
                                onClick={() => setMemberModalId(board.memberId)}
                            >
                                {board.memberNickname}
                            </button>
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
                                <img key={idx} src={path} alt={`첨부 이미지 ${idx + 1}`} className="post-image" />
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
                            {canDeleteBoard && (
                                <button className="btn" onClick={handleDeleteBoard}>글 삭제</button>
                            )}

                            {/* 삭제 버튼 옆에 작성자의 경우 수정 버튼이 나오도록 제작 */}
                            {board.isDeleted === "N" && isOwner && (
                                <button className="btn" onClick={() => navigate(`/board/${boardId}/edit`)}>
                                    수정
                                </button>
                            )}
                        </div>
                    </div>

                    <section className="comment-section">
                        <h2 className="comment-section__title">댓글 <span>{comments.length}</span></h2>

                        <div className="comment-form">
                            <textarea
                                className="comment-form__textarea"
                                placeholder={loginUser ? "댓글을 입력하세요." : "로그인 후 댓글을 작성할 수 있습니다."}
                                disabled={!loginUser}
                                value={commentText}
                                onChange={(e) => setCommentText(e.target.value)}
                            />
                            <div className="comment-form__footer">
                                <span className="comment-form__hint">
                                    {commentError || (loginUser ? "" : "로그인하면 댓글을 남길 수 있어요")}
                                </span>
                                <button className="btn btn-primary" onClick={handleCommentSubmit}>
                                    댓글 등록
                                </button>
                            </div>
                        </div>


                        {/* 예시로 작성해뒀던 댓글을 실제 데이터로 매핑했음 */}
                        <ul className="comment-list">
                            {/* topComents = 답글이 아닌 댓글들(filter로 구분해놨었음) */}
                            {topComments.map((c) => ( 
                            //인자값만큼 반복해 출력함 / 내부 객체를 c로서 부름

                                <li key={c.commentId}> 
                                    <div className={`comment-item${c.isDeleted === "Y" ? " comment-item--deleted" : ""}`}>
                                        <div className="comment-item__avatar">
                                            {c.isDeleted === "Y" ? "?" : c.memberNickname?.charAt(0)}
                                            {/* 삭제되었을 경우 프로필 닉네임첫자 대신 ?로 작성됨 */}
                                        </div>
                                        <div className="comment-item__body">
                                            <div className="comment-item__meta">
                                                {c.isDeleted === "Y" ? (
                                                    <span className="comment-item__author">삭제된 댓글</span>
                                                ) : (
                                                    <button
                                                        type="button"
                                                        className="nickname-btn"
                                                        onClick={() => setMemberModalId(c.memberId)}
                                                    >
                                                        {c.memberNickname}
                                                    </button>
                                                )}
                                                <span>{c.commentDate}</span>
                                                {c.isDeleted === "N" && loginUser && (
                                                    <button
                                                        className="comment-item__reply-btn"
                                                        onClick={() => {
                                                            setReplyTo(replyTo === c.commentId ? null : c.commentId);
                                                            setReplyText("");
                                                        }}
                                                    >
                                                        답글
                                                    </button>
                                                )}
                                                {c.isDeleted === "N" && loginUser &&
                                                    (c.memberId === loginUser.memberId || loginUser.memberRole === "ADMIN") && (
                                                // 삭제되지 않았으며 / 작성자와 현재 로그인한 유저가 같을때만
                                                    <button
                                                        className="comment-item__reply-btn"
                                                        onClick={() => handleDeleteComment(c.commentId, c.memberId)}
                                                    >
                                                        삭제
                                                    </button>
                                                )}
                                            </div>
                                            <p className="comment-item__text">{c.commentContent}</p>
                                            {/* 댓글 본문 */}
                                        </div>
                                    </div>

                                    {/* 답글 작성 시도할때 부분 렌더링 */}
                                    {replyTo === c.commentId && (
                                        <div className="comment-form" style={{ marginLeft: 48 }}>
                                            <textarea
                                                className="comment-form__textarea"
                                                placeholder="답글을 입력하세요."
                                                value={replyText}
                                                onChange={(e) => setReplyText(e.target.value)}
                                                //값이 바뀔때마다 저장해둠
                                            />
                                            <div className="comment-form__footer">
                                                <button className="btn" onClick={() => setReplyTo(null)}>취소</button>
                                                {/* 취소할 경우 작성한것 null로 변경 */}
                                                
                                                <button className="btn btn-primary" onClick={handleReplySubmit}>
                                                    {/* 부모가 존재하는 답글이기 때문에 handelReplySubmit 호출 */}
                                                    답글 등록
                                                </button>
                                            </div>
                                        </div>
                                    )}
                                    

                                    {/* topComments 내부에 돌아가는 댓글임 */}
                                    {/* for i / j 형식으로 돌아가지만, 각자 내부에 가지고있는 멤버 답글이 다르므로 한 댓글의
                                        답글을 다 표시하기 전까진 다음 댓글로 이동하지 않을것.
                                    */}
                                    {repliesOf(c.commentId).map((r) => (
                                    //삭제 답글 처리는 댓글과 동일함
                                        <div
                                            key={r.commentId}
                                            className={`comment-item comment-item--reply${r.isDeleted === "Y" ? " comment-item--deleted" : ""}`}
                                            
                                        >
                                            <div className="comment-item__avatar">
                                                {r.isDeleted === "Y" ? "?" : r.memberNickname?.charAt(0)}
                                            </div>
                                            <div className="comment-item__body">
                                                <div className="comment-item__meta">
                                                    {r.isDeleted === "Y" ? (
                                                        <span className="comment-item__author">삭제된 댓글</span>
                                                    ) : (
                                                        <button
                                                            type="button"
                                                            className="nickname-btn"
                                                            onClick={() => setMemberModalId(r.memberId)}
                                                        >
                                                            {r.memberNickname}
                                                        </button>
                                                    )}
                                                    <span>{r.commentDate}</span>
                                                    {r.isDeleted === "N" && loginUser &&
                                                        (r.memberId === loginUser.memberId || loginUser.memberRole === "ADMIN") && (
                                                        <button
                                                            className="comment-item__reply-btn"
                                                            onClick={() => handleDeleteComment(r.commentId, r.memberId)}
                                                        >
                                                            삭제
                                                        </button>
                                                    )}
                                                </div>
                                                <p className="comment-item__text">{r.commentContent}</p>
                                            </div>
                                        </div>
                                    ))}


                                    
                                </li>
                            ))}
                            {/* 답글 폼 끝나는 구간 */}
                        </ul>
                        {/* 댓글 폼 끝나는 구간 */}
                    </section>
                </div>

                {/* 닉네임 클릭 시 열리는 회원 정보 모달 (게시글 작성자 / 댓글 작성자 공용) */}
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

export default BoardDetail;