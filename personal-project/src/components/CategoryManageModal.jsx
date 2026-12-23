import { useEffect, useState } from "react";
import "../css/CategoryManageModal.css";

function CategoryManageModal({ onClose }) {
    const [categories, setCategories] = useState([]);
    const [newName, setNewName] = useState("");
    const [errorMsg, setErrorMsg] = useState("");
    const [submitting, setSubmitting] = useState(false);

    // 목록 불러오기 (열릴 때 1번, 생성/삭제 후 다시 호출)
    const loadCategories = () => {
        fetch("/api/board/categories")
            .then((res) => res.json())
            .then((data) => setCategories(Array.isArray(data) ? data : []))
            .catch(console.error);
    };

    useEffect(() => {
        loadCategories();
    }, []);

    // 카테고리 생성
    const handleCreate = async (e) => {
        e.preventDefault();
        setErrorMsg("");
        if (!newName.trim()) return setErrorMsg("카테고리 이름을 입력해 주세요.");

        try {
            setSubmitting(true);
            const res = await fetch("/api/admin/categories/create", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ categoryName: newName.trim() }),
            });
            if (!res.ok) {
                setErrorMsg(await res.text());
                return;
            }
            setNewName("");
            loadCategories();
        } catch (err) {
            console.error(err);
            setErrorMsg("서버와 통신할 수 없습니다.");
        } finally {
            setSubmitting(false);
        }
    };

    // 카테고리 삭제 (사유는 선택 입력)
    const handleDelete = async (cat) => {
        setErrorMsg("");
        if (cat.isDefault === "Y") return setErrorMsg("기본 카테고리는 삭제할 수 없습니다.");
        if (!window.confirm(`'${cat.categoryName}' 카테고리를 삭제하시겠습니까?\n이 카테고리의 글은 '일반'으로 이동합니다.`)) return;

        const reason = window.prompt("삭제 사유 (선택, 비워도 됩니다)", "");
        if (reason === null) return;   // 취소

        try {
            const res = await fetch(`/api/admin/categories/delete/${cat.categoryId}`, {
                method: "DELETE",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ reason }),
            });
            if (!res.ok) {
                setErrorMsg(await res.text());
                return;
            }
            loadCategories();
        } catch (err) {
            console.error(err);
            setErrorMsg("서버와 통신할 수 없습니다.");
        }
    };

    return (
        <div className="modal-backdrop" onClick={onClose}>
            <div className="modal category-modal" onClick={(e) => e.stopPropagation()}>
                <h2 className="auth-card__title">카테고리 관리</h2>

                {/* 생성 폼 */}
                <form className="category-create-form" onSubmit={handleCreate}>
                    <input
                        className="form-input"
                        type="text"
                        maxLength={20}
                        placeholder="새 카테고리 이름 (최대 20자)"
                        value={newName}
                        onChange={(e) => setNewName(e.target.value)}
                    />
                    <button type="submit" className="btn btn-primary" disabled={submitting}>
                        추가
                    </button>
                </form>

                {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                {/* 목록 + 삭제 */}
                <ul className="category-list">
                    {categories.map((cat) => (
                        <li key={cat.categoryId} className="category-row">
                            <span>{cat.categoryName}</span>
                            {cat.isDefault === "Y" ? (
                                <span className="category-default">기본</span>
                            ) : (
                                <button type="button" className="btn" onClick={() => handleDelete(cat)}>
                                    삭제
                                </button>
                            )}
                        </li>
                    ))}
                </ul>

                <button type="button" className="btn" onClick={onClose}>닫기</button>
            </div>
        </div>
    );
}

export default CategoryManageModal;