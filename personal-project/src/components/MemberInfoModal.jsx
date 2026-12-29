import { useEffect, useState } from "react";
import "../css/MemberInfoModal.css";

// 프리셋 기간 (백엔드 허용 값과 동일해야 함)
const TIMEOUT_PRESETS = [
    { days: 1, label: "1일" },
    { days: 7, label: "7일" },
    { days: 30, label: "30일" },
];

function MemberInfoModal({ memberId, loginUser, onClose }) {
    const isAdmin = loginUser?.memberRole === "ADMIN";

    const [member, setMember] = useState(null);
    const [errorMsg, setErrorMsg] = useState("");
    const [reason, setReason] = useState("");
    const [submitting, setSubmitting] = useState(false);

    // 관리자는 전체 정보, 일반 사용자는 공개 정보를 조회
    const loadMember = () => {
        const url = isAdmin ? `/api/admin/members/${memberId}` : `/api/member/${memberId}`;
        fetch(url)
            .then((res) => {
                if (!res.ok) throw new Error("회원 정보를 불러오지 못했습니다.");
                return res.json();
            })
            .then((data) => {
                setMember(data);
                setErrorMsg("");
            })
            .catch((err) => setErrorMsg(err.message));
    };

    useEffect(() => {
        loadMember();
    }, [memberId]);

    // 타임아웃 적용 / 해제 (days가 null이면 해제)
    const sendTimeout = async (days) => {
        setErrorMsg("");
        if (days !== null && !reason.trim()) {
            return setErrorMsg("타임아웃 사유를 입력해 주세요.");
        }
        if (days !== null && !window.confirm(`${days}일 타임아웃을 적용하시겠습니까?`)) return;

        try {
            setSubmitting(true);
            const res = await fetch(`/api/admin/members/${memberId}/timeout`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ days, reason: days === null ? null : reason.trim() }),
            });
            if (!res.ok) {
                setErrorMsg(await res.text());
                return;
            }
            setReason("");
            loadMember();
        } catch (err) {
            console.error(err);
            setErrorMsg("서버와 통신할 수 없습니다.");
        } finally {
            setSubmitting(false);
        }
    };

    // 역할 변경 (승급/강등)
    const changeRole = async (role) => {
        setErrorMsg("");
        const label = role === "ADMIN" ? "운영자로 승급" : "일반 회원으로 강등";
        if (!window.confirm(`이 회원을 ${label}하시겠습니까?`)) return;

        try {
            setSubmitting(true);
            const res = await fetch(`/api/admin/members/${memberId}/role`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ role }),
            });
            if (!res.ok) {
                setErrorMsg(await res.text());
                return;
            }
            loadMember();
        } catch (err) {
            console.error(err);
            setErrorMsg("서버와 통신할 수 없습니다.");
        } finally {
            setSubmitting(false);
        }
    };

    if (!member && !errorMsg) return null;

    // 자기 자신은 역할 변경 버튼을 숨김 (서버에서도 400으로 막음)
    const isSelf = loginUser?.memberId === member?.memberId;

    return (
        <div className="modal-backdrop" onClick={onClose}>
            <div className="modal member-info-modal" onClick={(e) => e.stopPropagation()}>
                <h2 className="auth-card__title">회원 정보</h2>

                {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                {member && (
                    <>
                        <div className="member-info">
                            <p><strong>닉네임</strong> {member.memberNickname}</p>
                            <p><strong>가입일</strong> {member.memberJoinDate}</p>
                            <p><strong>역할</strong> {member.memberRole}</p>
                            <p><strong>작성 글</strong> {member.boardCount}개</p>
                            <p><strong>작성 댓글</strong> {member.commentCount}개</p>
                        </div>

                        {/* 관리자 전용 영역 */}
                        {isAdmin && (
                            <div className="member-admin-area">
                                <p><strong>아이디</strong> {member.memberLoginId}</p>
                                <p>
                                    <strong>타임아웃</strong>{" "}
                                    {member.blockedUntil ? `${member.blockedUntil}까지` : "정상"}
                                </p>

                                <textarea
                                    className="form-input member-reason"
                                    placeholder="타임아웃 사유 (필수)"
                                    value={reason}
                                    onChange={(e) => setReason(e.target.value)}
                                />

                                <div className="member-timeout-buttons">
                                    {TIMEOUT_PRESETS.map((p) => (
                                        <button
                                            key={p.days}
                                            type="button"
                                            className="btn"
                                            disabled={submitting}
                                            onClick={() => sendTimeout(p.days)}
                                        >
                                            {p.label} 타임아웃
                                        </button>
                                    ))}
                                    <button
                                        type="button"
                                        className="btn"
                                        disabled={submitting || !member.blockedUntil}
                                        onClick={() => sendTimeout(null)}
                                    >
                                        해제
                                    </button>
                                </div>

                                {/* 역할 변경: 본인이 아닐 때만 표시 */}
                                {!isSelf && (
                                    <div className="member-timeout-buttons">
                                        {member.memberRole === "USER" ? (
                                            <button
                                                type="button"
                                                className="btn"
                                                disabled={submitting}
                                                onClick={() => changeRole("ADMIN")}
                                            >
                                                운영자로 승급
                                            </button>
                                        ) : (
                                            <button
                                                type="button"
                                                className="btn"
                                                disabled={submitting}
                                                onClick={() => changeRole("USER")}
                                            >
                                                일반 회원으로 강등
                                            </button>
                                        )}
                                    </div>
                                )}
                            </div>
                        )}
                    </>
                )}

                <button type="button" className="btn" onClick={onClose}>닫기</button>
            </div>
        </div>
    );
}

export default MemberInfoModal;