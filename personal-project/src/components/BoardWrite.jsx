import { useState } from "react";
import { useNavigate } from "react-router";
import "../css/BoardList.css";
import "../css/BoardWrite.css";

const MAX_IMAGES = 10;

function BoardWrite() {
    const navigate = useNavigate();
    const [categoryId, setCategoryId] = useState("");
    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");
    const [images, setImages] = useState([]);
    const [submitting, setSubmitting] = useState(false);
    const [errorMsg, setErrorMsg] = useState("");

    const handleImageChange = (e) => {
    const files = Array.from(e.target.files);

    if (files.length > MAX_IMAGES) {
        setErrorMsg(`이미지는 최대 ${MAX_IMAGES}장까지 첨부할 수 있습니다.`);
        e.target.value = "";   // 선택 초기화
        setImages([]);
        return;
    }

    setErrorMsg("");
    setImages(files);
};

const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMsg("");

    if (!categoryId) return setErrorMsg("카테고리를 선택해 주세요.");
    if (!title.trim()) return setErrorMsg("제목을 입력해 주세요.");
    if (!content.trim()) return setErrorMsg("내용을 입력해 주세요.");

    const formData = new FormData();
    formData.append("boardTitle", title);
    formData.append("boardContent", content);
    formData.append("categoryId", categoryId);
    images.forEach((file) => formData.append("images", file));

    try {
        setSubmitting(true);
        const res = await fetch("/api/board", {
            method: "POST",
            body: formData,   // Content-Type은 직접 지정하지 않음
        });

        if (res.status === 401) {
            setErrorMsg("로그인이 필요합니다.");
            return;
        }
        if (!res.ok) {
            const message = await res.text();
            setErrorMsg(message || "등록에 실패했습니다.");
            return;
        }

        navigate("/");
    } catch (err) {
        console.error(err);
        setErrorMsg("서버와 통신할 수 없습니다.");
    } finally {
        setSubmitting(false);
    }
};

    return (
        <main className="board-container">
            <div className="board-card">
                <h1 className="board-title">글쓰기</h1>

                <form className="write-form" onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label" htmlFor="categoryId">카테고리</label>
                        <select
                            id="categoryId"
                            className="page-size-select write-select"
                            value={categoryId}
                            onChange={(e) => setCategoryId(e.target.value)}
                        >
                            <option value="">카테고리를 선택하세요</option>
                            {/* 임시 옵션: 나중에 CATEGORY 목록 API로 교체 */}
                            <option value="1">자유게시판</option>
                            <option value="2">질문게시판</option>
                        </select>
                    </div>

                    <div className="form-group">
                        <label className="form-label" htmlFor="title">제목</label>
                        <input
                            id="title"
                            className="form-input"
                            type="text"
                            placeholder="제목을 입력하세요"
                            maxLength={100}
                            value={title}
                            onChange={(e) => setTitle(e.target.value)}
                        />
                        <p className="write-counter">{title.length} / 100</p>
                    </div>

                    <div className="form-group">
                        <label className="form-label" htmlFor="content">내용</label>
                        <textarea
                            id="content"
                            className="write-textarea"
                            placeholder="내용을 입력하세요"
                            value={content}
                            onChange={(e) => setContent(e.target.value)}
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label" htmlFor="image">이미지 첨부 (최대 {MAX_IMAGES}장)</label>
                        <input
                            id="image"
                            className="write-file"
                            type="file"
                            accept="image/*"
                            multiple
                            onChange={handleImageChange}
                        />
                        {images.length > 0 && (
                            <p className="write-counter">{images.length} / {MAX_IMAGES}장 선택됨</p>
                        )}
                    </div>

                    {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                    <div className="write-actions">
                        <button type="button" className="btn" onClick={() => navigate(-1)}>
                            취소
                        </button>
                        <button type="submit" className="btn btn-primary" disabled={submitting}>
                            {submitting ? "등록 중..." : "등록"}
                        </button>
                    </div>
                </form>
            </div>
        </main>
    );
}

export default BoardWrite;