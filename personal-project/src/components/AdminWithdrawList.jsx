import { useEffect, useState } from "react";
import "../css/BoardList.css";
import MemberInfoModal from "./MemberInfoModal";

function AdminWithdrawList({ loginUser }) {
    const [members, setMembers] = useState([]);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [errorMsg, setErrorMsg] = useState("");
    const [successMsg, setSuccessMsg] = useState("");
    const [memberModalId, setMemberModalId] = useState(null);   // 회원 정보 모달 대상

    // 탈퇴 요청 목록 조회 (승인 후 재조회 포함)
    const loadList = () => {
        fetch(`/api/admin/members/withdraw-requests?page=${page}&size=10`)
            .then((res) => {
                if (res.status === 401) throw new Error("로그인이 필요합니다.");
                if (res.status === 403) throw new Error("운영자만 볼 수 있습니다.");
                return res.json();
            })
            .then((data) => {
                setMembers(Array.isArray(data) ? data : []);
                setErrorMsg("");
            })
            .catch((err) => setErrorMsg(err.message));
    };

    useEffect(() => {
        loadList();
    }, [page]);

    // 탈퇴 승인: 이력 저장 → 개인 정보 제거 → 로그 (서버 트랜잭션)
    const handleApprove = async (member) => {

        //기존 상태 메시지 초기화
        setErrorMsg("");
        setSuccessMsg("");
        if (!window.confirm(`'${member.memberLoginId}' 회원의 탈퇴를 승인하시겠습니까?\n개인 정보는 삭제되고 이력은 60일간 보관됩니다.`)) return;


        //탈퇴 승인 호출부
        const res = await fetch(`/api/admin/members/${member.memberId}/withdraw-approve`, {
            method: "POST",
        });
        if (!res.ok) {
            setErrorMsg(await res.text());
            return;
        }
        setSuccessMsg(`${member.memberId}번 회원의 탈퇴가 승인되었습니다.`);
        loadList();
    };

    if (errorMsg && members.length === 0) {
        return <p>{errorMsg}</p>;
    }

    return (
        <main className="board-container">
            <div className="board-card">
                <h1 className="board-title">탈퇴 요청 목록 (운영자)</h1>

                {errorMsg && <p className="field-message field-error">{errorMsg}</p>}
                {successMsg && <p className="field-message field-ok">{successMsg}</p>}

                <table className="post-table">
                    <thead>
                        <tr>
                            <th className="col-no">번호</th>
                            <th className="col-author">아이디</th>
                            <th className="col-author">닉네임</th>
                            <th className="col-date">가입일</th>
                            <th className="col-date">관리</th>
                        </tr>
                    </thead>
                    <tbody>
                        {members.length === 0 ? (
                            <tr><td colSpan={5} className="empty-row">탈퇴 요청이 없습니다.</td></tr>
                        ) : members.map((m) => (
                            <tr key={m.memberId}>
                                <td>
                                    {/* 회원 번호 클릭 시 회원 정보 모달 */}
                                    <button
                                        type="button"
                                        className="nickname-btn"
                                        onClick={() => setMemberModalId(m.memberId)}
                                    >
                                        {m.memberId}
                                    </button>
                                </td>
                                <td>{m.memberLoginId}</td>
                                <td>{m.memberNickname}</td>
                                <td>{m.memberJoinDate}</td>
                                <td>
                                    <button className="btn btn-primary" onClick={() => handleApprove(m)}>
                                        승인
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>

                <div className="pagination">
                    <button className="pagination__btn" disabled={page === 1} onClick={() => setPage(page - 1)}>‹ 이전</button>
                    <span className="pagination__num is-active">{page}</span>
                    <button className="pagination__btn" disabled={members.length < 10} onClick={() => setPage(page + 1)}>다음 ›</button>
                </div>
            </div>

            {/* 회원 번호 클릭 시 열리는 회원 정보 모달 */}
            {memberModalId && (
                <MemberInfoModal
                    memberId={memberModalId}
                    loginUser={loginUser}
                    onClose={() => setMemberModalId(null)}
                />
            )}
        </main>
    );
}

export default AdminWithdrawList;