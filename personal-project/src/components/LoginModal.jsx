import { useState } from "react";
import "../css/LoginModal.css";
import { useNavigate } from "react-router";

//로그인 이해 시작

function LoginModal({ onClose, onLoginSuccess }) {
    const navigate = useNavigate();



    const [form, setForm] = useState({
        memberLoginId: "",
        memberPwd: "",
    });
    //로그인하기 위해선 아이디와 비밀번호만 필요함

    const [errorMsg, setErrorMsg] = useState("");
    const [submitting, setSubmitting] = useState(false);




        const handleChange = (e) => {
            const { name, value } = e.target;
            setForm((prev) => ({ ...prev, [name]: value }));
        };

        const handleSubmit = async (e) => {
        e.preventDefault();
        setErrorMsg("");

        try {
            setSubmitting(true);
            const res = await fetch("/api/member/login", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(form),
            });

            if (!res.ok) {
                const message = await res.text();
                setErrorMsg(message || "아이디 또는 비밀번호를 확인해 주세요.");
                return;
            }

            const user = await res.json();
            onLoginSuccess(user);
            onClose();
            navigate("/");
        } catch (err) {
            console.error(err);
            setErrorMsg("서버와 통신할 수 없습니다. 잠시 후 다시 시도해 주세요.");
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="modal-backdrop" onClick={onClose}>
            <div className="modal" onClick={(e) => e.stopPropagation()}>
                <h2 className="auth-card__title">로그인</h2>

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label" htmlFor="login-id">로그인 ID</label>
                        <input
                            id="login-id"
                            name="memberLoginId"
                            className="form-input"
                            type="text"
                            value={form.memberLoginId}
                            onChange={handleChange}
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label" htmlFor="login-pwd">비밀번호</label>
                        <input
                            id="login-pwd"
                            name="memberPwd"
                            className="form-input"
                            type="password"
                            value={form.memberPwd}
                            onChange={handleChange}
                        />
                    </div>

                    {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                    <button type="submit" className="btn btn-primary" disabled={submitting}>
                        {submitting ? "처리 중..." : "로그인"}
                    </button>
                </form>

                <button type="button" className="btn" onClick={onClose}>
                    닫기
                </button>
            </div>
        </div>
    );
}

export default LoginModal;