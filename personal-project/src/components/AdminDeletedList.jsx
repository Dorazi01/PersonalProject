import { useEffect, useState } from "react";
import { Link } from "react-router";
import "../css/BoardList.css";
import AdminLogModal from "./AdminLogModal";

function AdminDeletedList() {
    const [boards, setBoards] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [errorMsg, setErrorMsg] = useState("");
    const [isLogOpen, setIsLogOpen] = useState(false);

    useEffect(() => {
        fetch(`/api/admin/boards/deleted?page=${page}&size=10`)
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
                //지금의 경우 삭제된 게시글 데이터가 없으면, 빈 객체로 표시
                setBoards(data.boards ?? []);
                setTotalPages(Math.max(data.totalPages ?? 1, 1));
                //똑같이 검색 결과가 없을때, 1페이지로만 표시함

                setErrorMsg("");
            })
            .catch((err) => setErrorMsg(err.message));
            //에러에 대비한 catch

    }, [page]);
    //를 페이지가 바뀔때마다 실행함


    if (errorMsg) return <p>{errorMsg}</p>;

    return (
        <main className="board-container">
            <div className="list-toolbar">
                <div className="list-toolbar__left" />
                <button className="btn btn-primary" onClick={() => setIsLogOpen(true)}>
                    📋 운영 로그
                </button>
            </div>
            <div className="board-card">
                <h1 className="board-title">삭제된 게시글 (운영자)</h1>
                <table className="post-table">
                    <thead>
                        <tr>
                            <th className="col-no">번호</th>
                            <th className="col-title">제목</th>
                            <th className="col-author">작성자</th>
                            <th className="col-date">날짜</th>
                        </tr>
                    </thead>
                    <tbody>
                        {/* 삭제된 게시글이 없을 때 */}
                        {boards.length === 0 ? (
                            <tr><td colSpan={4} className="empty-row">삭제된 게시글이 없습니다.</td></tr>
                        ) : boards.map((b) => ( //삼항연산자이므로, 삭제된 게시글이 하나라도 존재하면 아래 실행
                            <tr key={b.boardId}>
                                <td>{b.boardId}</td>
                                <td>
                                    <Link className="post-title" to={`/board/${b.boardId}`}>{b.boardTitle}</Link>
                                </td>
                                <td>{b.memberNickname}</td>
                                <td>{b.boardDate}</td>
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
                            {isLogOpen && (
                <AdminLogModal
                    onClose={() => setIsLogOpen(false)}
                    actionType="BOARD_DELETE"
                    title="게시글 삭제 로그"
                />
            )}
        </main>
        
    );
}

export default AdminDeletedList;    