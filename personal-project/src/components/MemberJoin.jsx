import { useState } from "react";
import "../css/MemberJoin.css";


function MemberJoin() {
    const [form, setForm] = useState({
        memberLoginId: "",
        memberPwd: "",
        memberPwdConfirm: "",
        memberNickname: "",
    });
    //유저 정보를 담을 useState제작

    const [errorMsg, setErrorMsg] = useState(""); //원래 사용하던 에러 발생시 작성될 에러메시지
    const [submitting, setSubmitting] = useState(false); //회원가입 시도를 했는지 / 안했는지 확인용

    const handleChange = (e) => {
        const { name, value } = e.target;
        setForm((prev) => ({ ...prev, [name]: value }));
        //입력창에 데이터가 들어올때마다 업데이트
    };

    const isPwdMismatch =
        form.memberPwdConfirm.length > 0 && form.memberPwd !== form.memberPwdConfirm;
        //비밀번호가 0번 이상이면서(시작하자마자 동일하다고 말하는거 방지) 둘이 다를때 <--

    const handleSubmit = async (e) => {
        //모두 입력 후 회원가입 버튼을 눌렀을 때
        e.preventDefault(); //페이지 새로고침 비활성화 (submit은 새로고침함)
        setErrorMsg("");    //눌렀을때 일단 이전 에러메시지 초기화

        if (form.memberPwd.length < 8) {        // 비밀번호 8자 이하일 때
            setErrorMsg("비밀번호는 8자 이상 입력해 주세요.");
            return;
        }
        if (form.memberPwd !== form.memberPwdConfirm) { //비밀번호 서로 다를 때
            setErrorMsg("비밀번호가 일치하지 않습니다.");
            return;
        }

        // 서버로는 비밀번호 확인 값을 보내지 않습니다.
        const payload = {
            memberLoginId: form.memberLoginId,
            memberPwd: form.memberPwd,
            memberNickname: form.memberNickname,
        };  //바로 아래서 payload객체를 spring에게 전송
        

        try {
            setSubmitting(true);
            const res = await fetch("/api/member/join", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload),
            });
            // res에 회원가입 정보가 담긴 payload를 담아서 spring의 /api/member/join을 POST방식으로 호출할것.

            if (!res.ok) {
                const text = await res.text();
                throw new Error(text || `서버 응답 오류: ${res.status}`);
            }//에러 발생시 에러 전송

            alert("회원가입이 완료되었습니다.");
            // TODO: 로그인 페이지로 이동 (react-router 사용 시 navigate("/login"))

        } catch (err) {
            console.error(err);
            setErrorMsg("회원가입에 실패했습니다. 잠시 후 다시 시도해 주세요.");
        } finally {

            setSubmitting(false);
            //전송 성공이던 실패던 일단 끝넀으니까 다시 false로 변경
        }
    };

    return (
        <div>
            <main className="board-container">
                <div className="auth-wrap">
                    <div className="auth-card auth-card--join">
                        <h1 className="auth-card__title">회원가입</h1>
                        <p className="auth-card__desc">커뮤니티에 오신 것을 환영합니다</p>

                        {/* submit버튼 클릭시 handlesubmit 발생 */}
                        <form onSubmit={handleSubmit}>
                            <div className="form-group">
                                <label className="form-label" htmlFor="memberLoginId">로그인 ID</label>
                                <div className="input-row">
                                    <input
                                        id="memberLoginId"
                                        name="memberLoginId"
                                        className="form-input"
                                        type="text"
                                        value={form.memberLoginId}
                                        onChange={handleChange}
                                    />
                                    <button type="button" className="btn">중복확인</button>
                                </div>
                            </div>

                            <div className="form-group">
                                <label className="form-label" htmlFor="memberNickname">닉네임</label>
                                <div className="input-row">
                                    <input
                                        id="memberNickname"
                                        name="memberNickname"
                                        className="form-input"
                                        type="text"
                                        value={form.memberNickname}
                                        onChange={handleChange}
                                    />
                                    <button type="button" className="btn">중복확인</button>
                                </div>
                            </div>

                            <div className="form-group">
                                <label className="form-label" htmlFor="memberPwd">비밀번호</label>
                                <input
                                    id="memberPwd"
                                    name="memberPwd"
                                    className="form-input"
                                    type="password"
                                    placeholder="8자 이상 입력하세요"
                                    value={form.memberPwd}
                                    onChange={handleChange}
                                />
                                <p className="field-message field-message--hint">8자 이상 입력해 주세요.</p>
                            </div>

                            <div className="form-group">
                                <label className="form-label" htmlFor="memberPwdConfirm">비밀번호 확인</label>
                                <input
                                    id="memberPwdConfirm"
                                    name="memberPwdConfirm"
                                    className={`form-input ${isPwdMismatch ? "form-input--error" : ""}`}
                                    type="password"
                                    placeholder="비밀번호를 한 번 더 입력하세요"
                                    value={form.memberPwdConfirm}
                                    onChange={handleChange}
                                />
                                {isPwdMismatch && (
                                    <p className="field-message field-error">비밀번호가 일치하지 않습니다.</p>
                                )}
                            </div>

                            {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                            <button type="submit" className="btn btn-primary" disabled={submitting}>
                                {submitting ? "처리 중..." : "가입하기"}
                            </button>
                        </form>

                        <p className="auth-card__footer">
                            이미 계정이 있으신가요? <a href="#">로그인</a>
                        </p>
                    </div>
                </div>
            </main>
        </div>
    );
}

export default MemberJoin;