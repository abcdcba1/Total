<script>
    import { onMount } from 'svelte';
    import { deserialize, enhance } from '$app/forms';
    import { goto } from '$app/navigation';
    import { page } from '$app/state';
    import DOMPurify from 'dompurify';

    let { data } = $props();

    // --- 상태 관리 ---
    let mode = data?.mode;
    let postId = $derived(page.url.searchParams.get('edit') ?? '');
    let title = $state(data?.result?.title || '');

    let editorElement;
    let quill;

    // 댓글 상태
    let editingId = $state(null);
    let editContent = $state('');
    let replyingId = $state(null);
    let replyContent = $state('');
    let newCommentContent = $state('');

    // --- 1. 에디터 초기화 및 이미지 데이터 주입 ---
    onMount(async () => {
        const { default: Quill } = await import('quill');
        await import('quill/dist/quill.snow.css');

        quill = new Quill(editorElement, {
            theme: 'snow',
            modules: {
                toolbar: {
                    container: [
                        ['bold', 'italic'],
                        ['image', 'link'],
                        [{ 'header': 1 }, { 'header': 2 }]
                    ],
                    handlers: { image: imageHandler }
                }
            }
        });

        const initialHtml = data?.result?.html || data?.result?.content || '';
        if (initialHtml) {
            const cleanHtml = DOMPurify.sanitize(initialHtml);
            quill.root.innerHTML = cleanHtml;
        }
    });

    // --- 2. 이미지 업로드 핸들러 ---
    async function imageHandler() {
        const input = document.createElement('input');
        input.type = 'file';
        input.accept = 'image/*';
        input.click();

        input.onchange = async () => {
            const file = input.files[0];
            if (!file) return;

            const formData = new FormData();
            formData.append('file', file);

            try {
                const res = await fetch('?/image', 
                    { method: 'POST', 
                    body: formData 
                });
                const result = deserialize(await res.text());

                if (result.type === 'success' && result.data?.url) {
                    const range = quill.getSelection(true);
                    quill.insertEmbed(range.index, 'image', result.data.url);
                    quill.setSelection(range.index + 1);
                } else {
                    alert('イメージアップロード失敗');
                }
            } catch (err) {
                console.error('ネットワークエラー発生', err);
            }
        };
    }

    // --- 3. 게시글 저장 (등록/수정) ---
    async function savePost() {
        if (!title.trim()) return alert('タイトル入力');
        const htmlContent = DOMPurify.sanitize(quill.root.innerHTML);
        if (htmlContent === '<p><br></p>') return alert('内容入力');

        const formData = new FormData();
        formData.append('title', title);
        formData.append('html', htmlContent);

        const url = mode === 'root' ? '?/root' : `?/edit&edit=${postId}`;
        const response = await fetch(url, { method: 'POST', body: formData });
        const result = deserialize(await response.text());

        if (result.type === 'redirect') {
            alert(mode === 'root' ? '登録成功' : '修正成功');
            goto(result.location);
        } else {
            alert('失敗');
        }
    }

    // --- 4. 댓글/삭제 즉시 반영 핸들러 ---
    const handleUpdate = () => {
        return async ({ result, update }) => {
            if (result.type === 'error' || result.type === 'failure') {
                alert(result.data?.message || 'エラー発生');
                return;
            }
            await update();
            editingId = null;
            replyingId = null;
            newCommentContent = '';
            editContent = '';
        };
    };

    function startEdit(c) { editingId = c.id; editContent = c.content; replyingId = null; }
</script>

<svelte:head>
  <title>投稿</title>
</svelte:head>

<div class="container py-5">
    <div class="card shadow-sm p-4 mb-5">
        <h2 class="mb-4 fw-bold">{mode === 'root' ? '投稿' : '修正'}</h2>
        <input type="text" bind:value={title} class="form-control form-control-lg mb-3" placeholder="タイトル" />
        <div class="editor-wrapper mb-4">
            <div bind:this={editorElement} style="height: 400px; background: white;"></div>
        </div>
        <div class="d-flex gap-2 justify-content-end">
            <button class="btn btn-light border" onclick={() => history.back()}>취소</button>
            <button class="btn btn-primary px-5" onclick={savePost}>{mode === 'root' ? '登録' : '修正完了'}</button>
        </div>
    </div>
</div>

<style>
    :global(.ql-container) { font-size: 1.1rem; border-bottom-left-radius: 0.5rem; border-bottom-right-radius: 0.5rem; }
    :global(.ql-toolbar) { border-top-left-radius: 0.5rem; border-top-right-radius: 0.5rem; background: #f8f9fa; }
    :global(.ql-editor img) { max-width: 100%; height: auto; display: block; margin: 10px 0; }
    .ms-5 { margin-left: 3rem !important; }
</style>