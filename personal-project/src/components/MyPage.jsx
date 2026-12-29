import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import "../css/BoardList.css";
import "../css/MyPage.css";

function MyPage({ loginUser, setLoginUser }) {
    const navigate = useNavigate();

    const [info, setInfo] = useState(null);
    const [errorMsg, setErrorMsg] = useState("");
    const [successMsg, setSuccessMsg] = useState("");

    const [nickname, setNickname] = useState("");
    const [currentPwd, setCurrentPwd] = useState("");
    const [newPwd, setNewPwd] = useState("");
    const [withdrawPwd, setWithdrawPwd] = useState("");

    // 마이페이지 정보 조회 (아이디 포함)
    const loadInfo = () => {
        fetch("/api/member/mypage")
            .then((res) => {
                if (res.status === 401) throw new Error("로그인이 필요합니다.");
                return res.json();
            })
            .then((data) => {
                setInfo(data);
                setNickname(data.memberNickname);
            })
            .catch((err) => setErrorMsg(err.message));
    };

    useEffect(() => {
        if (!loginUser) {
            setErrorMsg("로그인이 필요합니다.");
            return;
        }
        loadInfo();
    }, [loginUser]);

    // 닉네임 변경 (성공 시 헤더 갱신)
    const handleNicknameSubmit = async (e) => {
        e.preventDefault();
        setErrorMsg("");
        setSuccessMsg("");
        const res = await fetch("/api/member/mypage/nickname", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ nickname }),
        });
        if (!res.ok) return setErrorMsg(await res.text());
        setSuccessMsg("닉네임이 변경되었습니다.");
        setLoginUser({ ...loginUser, memberNickname: nickname.trim() });
        loadInfo();
    };

    // 비밀번호 변경
    const handlePasswordSubmit = async (e) => {
        e.preventDefault();
        setErrorMsg("");
        setSuccessMsg("");
        const res = await fetch("/api/member/mypage/password", {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ currentPwd, newPwd }),
        });
        if (!res.ok) return setErrorMsg(await res.text());
        setCurrentPwd("");
        setNewPwd("");
        setSuccessMsg("비밀번호가 변경되었습니다.");
    };

    // 탈퇴 요청 (성공 시 세션이 서버에서 종료되므로 프론트 상태도 초기화)
    const handleWithdraw = async (e) => {
        e.preventDefault();
        setErrorMsg("");
        setSuccessMsg("");
        if (!withdrawPwd.trim()) return setErrorMsg("비밀번호를 입력해 주세요.");
        if (!window.confirm("탈퇴를 요청하시겠습니까?\n운영자 승인 후 개인 정보가 삭제됩니다.")) return;

        const res = await fetch("/api/member/withdraw", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ currentPwd: withdrawPwd }),
        });
        if (!res.ok) return setErrorMsg(await res.text());
        alert("탈퇴 요청이 접수되었습니다. 운영자 승인 후 처리됩니다.");
        setLoginUser(null);
        navigate("/");
    };

    if (errorMsg && !info) {
        return (
            <main className="board-container">
                <div className="board-card"><p className="empty-row">{errorMsg}</p></div>
            </main>
        );
    }
    if (!info) return <p>불러오는 중...</p>;

    return (
        <main className="board-container">
            <div className="board-card">
                <h1 className="board-title">마이페이지</h1>

                <section className="mypage-section">
                    <p><strong>아이디</strong> {info.memberLoginId}</p>
                    <p><strong>닉네임</strong> {info.memberNickname}</p>
                    <p><strong>가입일</strong> {info.memberJoinDate}</p>
                    <p><strong>역할</strong> {info.memberRole}</p>
                    <p><strong>작성 글</strong> {info.boardCount}개</p>
                    <p><strong>작성 댓글</strong> {info.commentCount}개</p>
                </section>

                {errorMsg && <p className="field-message field-error">{errorMsg}</p>}
                {successMsg && <p className="field-message field-ok">{successMsg}</p>}

                <section className="mypage-section">
                    <h2 className="mypage-title">닉네임 변경</h2>
                    <form className="mypage-form" onSubmit={handleNicknameSubmit}>
                        <input
                            className="form-input"
                            type="text"
                            maxLength={20}
                            value={nickname}
                            onChange={(e) => setNickname(e.target.value)}
                        />
                        <button type="submit" className="btn btn-primary">저장</button>
                    </form>
                </section>

                <section className="mypage-section">
                    <h2 className="mypage-title">비밀번호 변경</h2>
                    <form className="mypage-form-col" onSubmit={handlePasswordSubmit}>
                        <input
                            className="form-input"
                            type="password"
                            placeholder="현재 비밀번호"
                            value={currentPwd}
                            onChange={(e) => setCurrentPwd(e.target.value)}
                        />
                        <input
                            className="form-input"
                            type="password"
                            placeholder="새 비밀번호 (8자 이상)"
                            value={newPwd}
                            onChange={(e) => setNewPwd(e.target.value)}
                        />
                        <button type="submit" className="btn btn-primary">변경</button>
                    </form>
                </section>

                <section className="mypage-section mypage-danger">
                    <h2 className="mypage-title">회원 탈퇴</h2>
                    <p className="mypage-notice">탈퇴 요청 후 운영자 승인 시 개인 정보가 삭제되며, 작성한 글과 댓글은 유지됩니다.</p>
                    <form className="mypage-form" onSubmit={handleWithdraw}>
                        <input
                            className="form-input"
                            type="password"
                            placeholder="비밀번호 확인"
                            value={withdrawPwd}
                            onChange={(e) => setWithdrawPwd(e.target.value)}
                        />
                        <button type="submit" className="btn">탈퇴 요청</button>
                    </form>
                </section>
            </div>
        </main>
    );
}

export default MyPage;