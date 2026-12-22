import { useEffect, useState } from "react";
import "../css/AdminLogModal.css";


//이 jsx는 AdminDeletedList.jsx에서 로그 클릭시 상세 내용을 출력하는 파일
function AdminLogModal({ onClose, actionType, title = "운영 로그" }) {
    const [logs, setLogs] = useState([]);
    const [detail, setDetail] = useState(null);
    const [errorMsg, setErrorMsg] = useState("");

    useEffect(() => {
        fetch(`/api/admin/logs?actionType=${actionType}&page=1&size=50`)
            .then((res) => {
                if (!res.ok) throw new Error("운영 로그를 불러오지 못했습니다.");
                return res.json();
            })
            .then((data) => setLogs(data.logs ?? []))
            .catch((err) => setErrorMsg(err.message));
    }, [actionType]);

    // 행 클릭 시 상세 조회
        // 행 클릭 시 상세 조회
    const handleSelect = (logId) => {
        fetch(`/api/admin/logs/${logId}`)
            .then((res) => {
                if (!res.ok) throw new Error("상세 정보를 불러오지 못했습니다.");
                return res.json();
            })
            .then((data) => {
                setErrorMsg("");
                setDetail(data);
            })
            .catch((err) => setErrorMsg(err.message));
    };

    // 목록으로 돌아갈 때 이전 에러 메시지도 함께 지움
    const handleBackToList = () => {
        setErrorMsg("");
        setDetail(null);
    };

    return (
        <div className="modal-backdrop" onClick={onClose}>
            <div className="modal admin-log-modal" onClick={(e) => e.stopPropagation()}>
                 <h2 className="auth-card__title">{title}</h2>

                {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                {detail ? (
                    <div className="admin-log-detail">
                        <p><strong>일시</strong> {detail.actionDate}</p>
                        <p><strong>운영자</strong> {detail.adminNickname}</p>
                        <p><strong>행위</strong> {detail.actionType}</p>
                        <p><strong>대상</strong> {detail.targetType} #{detail.targetId}</p>
                        <p><strong>사유</strong> {detail.reason ?? "-"}</p>
                        <button className="btn" onClick={handleBackToList}>목록으로</button>
                    </div>
                ) : (
                    <table className="post-table">
                        <thead>
                            <tr>
                                <th>일시</th>
                                <th>운영자</th>
                                <th>대상</th>
                                <th>사유</th>
                            </tr>
                        </thead>
                        <tbody>
                            {logs.length === 0 ? (
                                <tr><td colSpan={4} className="empty-row">운영 로그가 없습니다.</td></tr>
                            ) : logs.map((l) => (
                                <tr key={l.logId} className="admin-log-row" onClick={() => handleSelect(l.logId)}>
                                    <td>{l.actionDate}</td>
                                    <td>{l.adminNickname}</td>
                                    <td>{l.targetType} #{l.targetId}</td>
                                    <td>{l.reason ?? "-"}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}

                {/* 모달창 닫기 */}
                <button type="button" className="btn" onClick={onClose}>닫기</button>
            </div>
        </div>
    );
}

export default AdminLogModal;