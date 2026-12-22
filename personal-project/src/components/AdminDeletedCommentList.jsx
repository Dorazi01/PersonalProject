import { useEffect, useState } from "react";
import { Link } from "react-router";
import "../css/BoardList.css";
import AdminLogModal from "./AdminLogModal";
import "../css/AdminLogModal.css";

function AdminDeletedCommentList() {
    const [comments, setComments] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [errorMsg, setErrorMsg] = useState("");
    const [isLogOpen, setIsLogOpen] = useState(false);
    const [selectedLogDetail, setSelectedLogDetail] = useState(null);

    useEffect(() => {
        fetch(`/api/admin/comments/deleted?page=${page}&size=10`)
        //이곳에서 인터셉터 먼저 실행 후, 인증되면 어드민 컨트롤러에서 작동

            //401일 경우 : 로그인X , 403일 경우 : 인가되지 않은 사용자
            .then((res) => {
                if (res.status === 401) throw new Error("로그인이 필요합니다.");
                if (res.status === 403) throw new Error("운영자만 볼 수 있습니다.");
                return res.json();
            })
            .then((data) => {
                //인증에 성공했을 때

                //널 병합 연산자 : 왼쪽 값이 null이거나, undefined일 때만 오른쪽 값을 사용함
                //지금의 경우 삭제된 댓글 데이터가 없으면, 빈 배열로 표시
                setComments(data.comments ?? []);
                setTotalPages(Math.max(data.totalPages ?? 1, 1));
                //똑같이 검색 결과가 없을때, 1페이지로만 표시함

                setErrorMsg("");
            })
            .catch((err) => setErrorMsg(err.message));
            //에러에 대비한 catch

    }, [page]);
    //를 페이지가 바뀔때마다 실행함
    const handleCommentClick = (c) => {
    console.log("클릭됨", c.commentId, c.logId);
    if (!c.logId) {
        setSelectedLogDetail({ noLog: true, commentId: c.commentId });
        return;
    }
    fetch(`/api/admin/logs/${c.logId}`)
        .then((res) => {
            // console.log("상세 응답 상태:", res.status);
            return res.json();
        })
        .then((data) => {
            // console.log("상세 데이터:", data);
            setSelectedLogDetail(data); 
        })
        .catch(console.error);
};


    if (errorMsg) return <p>{errorMsg}</p>;

    return (
        
        <main className="board-container">
            {/* 댓글 로그 상세: 행 클릭 시에만 표시 */}
            {selectedLogDetail && (
                <div className="modal-backdrop" onClick={() => setSelectedLogDetail(null)}>
                    <div className="modal admin-log-modal" onClick={(e) => e.stopPropagation()}>
                        {selectedLogDetail.noLog ? (
                            <>
                                <h2 className="auth-card__title">삭제 로그 없음</h2>
                                <p>작성자가 삭제한 댓글입니다.</p>
                            </>
                        ) : (
                            <>
                                <h2 className="auth-card__title">댓글 #{selectedLogDetail.targetId} 삭제 로그</h2>
                                <div className="admin-log-detail">
                                    <p><strong>일시</strong> {selectedLogDetail.actionDate}</p>
                                    <p><strong>운영자</strong> {selectedLogDetail.adminNickname}</p>
                                    <p><strong>행위</strong> {selectedLogDetail.actionType}</p>
                                    <p><strong>대상</strong> {selectedLogDetail.targetType} #{selectedLogDetail.targetId}</p>
                                    <p><strong>사유</strong> {selectedLogDetail.reason ?? "-"}</p>
                                </div>
                            </>
                        )}
                        <button type="button" className="btn" onClick={() => setSelectedLogDetail(null)}>닫기</button>
                    </div>
                </div>
            )}
            <div className="list-toolbar">
                <div className="list-toolbar__left" />
                <button className="btn btn-primary" onClick={() => setIsLogOpen(true)}>
                    📋 운영 로그
                </button>
            </div>
            <div className="board-card">
                <h1 className="board-title">삭제된 댓글 (운영자)</h1>
                <table className="post-table">
                    <thead>
                        <tr>
                            <th className="col-no">번호</th>
                            <th className="col-title">내용</th>
                            <th className="col-author">작성자</th>
                            <th className="col-date">날짜</th>
                        </tr>
                    </thead>
                    <tbody>
                        {/* 삭제된 댓글이 없을 때 */}
                        {comments.length === 0 ? (
                            <tr><td colSpan={4} className="empty-row">삭제된 댓글이 없습니다.</td></tr>
                        ) : comments.map((c) => ( //삼항연산자이므로, 삭제된 댓글이 하나라도 존재하면 아래 실행
                            <tr
                                key={c.commentId}
                                onClick={() => handleCommentClick(c)}   // 행 클릭 시 해당 댓글의 로그 상세 조회
                                style={{ cursor: "pointer" }}
                            >
                                <td>{c.commentId}</td>
                                <td>
                                    {/* 원 글 링크는 제거하고, 댓글 내용을 텍스트로만 표시 */}
                                    {c.commentContent}
                                </td>
                                <td>{c.memberNickname}</td>
                                <td>{c.commentDate}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
                {/* 페이지네이션으로 검색 쿼리 결과 적용 */}
                <div className="pagination">
                    <button className="pagination__btn" disabled={page === 1} onClick={() => setPage(page - 1)}>‹ 이전</button>
                    <span className="pagination__num is-active">{page} / {totalPages}</span>
                    <button className="pagination__btn" disabled={page >= totalPages} onClick={() => setPage(page + 1)}>다음 ›</button>
                </div>
            </div>
            {/* 댓글 삭제 로그만 조회하도록 actionType을 COMMENT_DELETE로 지정 */}
            {isLogOpen && (
                <AdminLogModal
                    onClose={() => setIsLogOpen(false)}
                    actionType="COMMENT_DELETE"
                    title="댓글 삭제 로그"
                />
            )}
        </main>
    );
}

export default AdminDeletedCommentList;