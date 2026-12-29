import { useState, useEffect } from "react";
import { useNavigate, useParams } from "react-router";
import "../css/BoardList.css";
import "../css/BoardWrite.css";

const MAX_IMAGES = 10;


// 추가 : BoardWrite를 수정 폼으로도 사용할 수 있게 제작함
// 방법 : userParams를 사용해 동작을 다르게 하게끔 제작
// 추가된 위치 : userEffect, handleSubmit에 조건을 통해 확인

function BoardWrite() {
    //useState 변수 생성
    const navigate = useNavigate();
    const [categoryId, setCategoryId] = useState("");
    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");
    const [images, setImages] = useState([]);
    const [submitting, setSubmitting] = useState(false);
    const [errorMsg, setErrorMsg] = useState("");
    const [categories, setCategories] = useState([]);
    
    // 현재 Params로 BoardId를 가져온다면
    const { boardId } = useParams();
    // 그것의 유무를 통해 글 수정인지 새로 작성인지 확인
    const isEdit = Boolean(boardId);

    //등록된 카테고리 정보 가져오기
    useEffect(() => {
        fetch("/api/board/categories")
            .then((res) => res.json())
            .then((data) => setCategories(Array.isArray(data) ? data : []))
            .catch(console.error);
    }, []);

    // 수정 모드일 때 기존 글 내용 채우기
    useEffect(() => {
        if (!isEdit) return;
        fetch(`/api/board/${boardId}`)
            .then((res) => res.json())
            .then((data) => {
                setTitle(data.boardTitle);
                setContent(data.boardContent);
                setCategoryId(String(data.categoryId));
            })
            .catch(console.error);
    }, [boardId]);

    // 값이 바뀔때마다 부르는 객체의 files목록을 files에 넣음
    const handleImageChange = (e) => {
        const files = Array.from(e.target.files);

        // 10장 이상의 이미지가 첨부되었을 때
        if (files.length > MAX_IMAGES) {
            setErrorMsg(`이미지는 최대 ${MAX_IMAGES}장까지 첨부할 수 있습니다.`);
            e.target.value = "";   // 선택 초기화
            setImages([]);
            return;
        }

        setErrorMsg("");
        setImages(files);
    };
    
    // 제작된 글 데이터를 DB에 업로드
    const handleSubmit = async (e) => {
        e.preventDefault();
        setErrorMsg("");

        // 예외 처리
        if (!categoryId) return setErrorMsg("카테고리를 선택해 주세요.");
        if (!title.trim()) return setErrorMsg("제목을 입력해 주세요.");
        if (!content.trim()) return setErrorMsg("내용을 입력해 주세요.");


        //수정 처리 : PutMapping
         if (isEdit) {
        const res = await fetch(`/api/board/${boardId}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                boardTitle: title,
                boardContent: content,
                categoryId: Number(categoryId),
            }),
        });
        if (!res.ok) return setErrorMsg(await res.text());
        navigate(`/board/${boardId}`);
        return;
    }

        // FormData() api는 자동으로 id안에 값을 넣어주는 input태그와 같은 역할을 함
        const formData = new FormData();
        formData.append("boardTitle", title);
        formData.append("boardContent", content);
        formData.append("categoryId", categoryId);

        images.forEach((file) => formData.append("images", file));
        // 이미지의 경우 여러개이므로, 갯수만큼 반복

        // 데이터 전송 요청
        try {
            //여러번 전송을 막기위한 setSubmitting 변수 변경
            setSubmitting(true);
            const res = await fetch("/api/board", {
                method: "POST",
                body: formData,   // Content-Type은 직접 지정하지 않음
            });

            // 유저 인증 실패시
            if (res.status === 401) {
                setErrorMsg("로그인이 필요합니다.");
                return;
            }
            
            // 등록을 성공했다는 결과가 오지 않았을 때
            if (!res.ok) {
                const message = await res.text();
                setErrorMsg(message || "등록에 실패했습니다.");
                return;
            }
            
            //게시글 리스트 화면으로 이동
            navigate("/");

            //백엔드에서 임의로 설정하거나, 자동으로 오류 발생시
        } catch (err) {
            console.error(err);
            setErrorMsg("서버와 통신할 수 없습니다.");
        } finally {
            setSubmitting(false);
            // 전송이 끝났다는 것을 알리기 위한 setSubmitting 변수 변경
        }
    };


    // 화면 출력부
    return (
        <main className="board-container">
            <div className="board-card">
                <h1 className="board-title">글쓰기</h1>

                {/* 글 작성하는 화면, 작성 완료시 handleSubmit을 호출함 */}
                <form className="write-form" onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label className="form-label" htmlFor="categoryId">카테고리</label>


                        {/* 카테고리 설정, 추가된 카테고리의 정보를 모두 가져옴 + 아무것도 선택되지 않았을 경우 자동으로 일반으로 이동 */}
                        <select
                            id="categoryId"
                            className="page-size-select write-select"
                            value={categoryId}
                            onChange={(e) => setCategoryId(e.target.value)}
                        >
                            <option value="">카테고리를 선택하세요</option>
                            {/* 카테고리는 DB 목록에서 동적으로 가져옴 */}
                            {/* map은 변수 내부의 멤버 갯수만큼 반복 */}
                            {categories.map((cat) => (
                                <option key={cat.categoryId} value={cat.categoryId}>
                                    {cat.categoryName}
                                </option>
                            ))}
                        </select>
                    </div>


                    {/* FormData에 매핑할 form들 */}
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
                            onChange={handleImageChange} // 값이 바뀔 때 마다 DB에 전송할 이미지 배열 최신화
                        />
                        {images.length > 0 && (
                            <p className="write-counter">{images.length} / {MAX_IMAGES}장 선택됨</p>
                        )}
                    </div>


                    {/* 에러 발생시 나타낼 부분 렌더링 */}
                    {errorMsg && <p className="field-message field-error">{errorMsg}</p>}

                    {/* 취소 버튼 */}
                    <div className="write-actions">
                        <button type="button" className="btn" onClick={() => navigate(-1)}>
                            취소
                        </button>
                    {/* 등록중일땐 누르지 못하게 막음 (중복 클릭 방지) */}
                        <button type="submit" className="btn btn-primary" disabled={submitting}>
                            {submitting ? "처리 중..." : isEdit ? "수정" : "등록"}
                        </button>
                    </div>
                </form>
            </div>
        </main>
    );
}

export default BoardWrite;