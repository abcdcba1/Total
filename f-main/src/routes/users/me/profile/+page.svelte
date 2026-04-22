<script>
    import { goto } from '$app/navigation';
    import { enhance } from '$app/forms';
    
    let { data, form } = $props();
    let profile = $derived(data.profile);
    
    let isUploading = $state(false);
    let isEditing = $state(false);

    $effect(() => {
        if (data.authError) {
            alert(data.message);
            goto('/tokens/login');
        }
    });

    // 파일 선택 시 폼을 찾아서 강제로 제출시킴
    function triggerImageUpload(e) {
        const file = e.target.files[0];
        if (file) {
            isUploading = true;
            // 가장 가까운 form 요소를 찾아 제출
            e.target.closest('form').requestSubmit();
        }
    }
</script>

<svelte:head>
  <title>マイ</title>
</svelte:head>

<div class="container py-5">
    {#if data.status === 200 && profile}
        <div class="row justify-content-center">
            <div class="col-md-8 col-lg-6">
                <div class="card shadow-lg border-0 rounded-4 overflow-hidden">
                    <div class="bg-primary py-5"></div>
                    
                    <div class="card-body p-4 pt-0 text-center">
                        <div class="position-relative d-inline-block shadow-sm rounded-circle bg-white p-1" style="margin-top: -75px;">
                            <img 
                                src={profile.url || 'https://via.placeholder.com/150'} 
                                alt="Profile" 
                                class="rounded-circle object-fit-cover" 
                                style="width: 150px; height: 150px;" 
                            />
                            
                            <form method="POST" action="?/uploadImage" enctype="multipart/form-data" use:enhance={() => {
                                return async ({ result }) => {
                                    if (result.type === 'success') {
                                        location.reload(); // 성공 시 새로고침
                                    } else {
                                        isUploading = false;
                                        alert('イメージアップロード失敗');
                                    }
                                };
                            }}>
                                <label for="fileInput" class="btn btn-dark btn-sm rounded-circle position-absolute bottom-0 end-0 p-2 border border-2 border-white shadow">
                                    {isUploading ? '...' : '📸'}
                                </label>
                                <input 
                                    type="file" 
                                    id="fileInput" 
                                    name="file" 
                                    accept="image/*" 
                                    class="d-none" 
                                    onchange={triggerImageUpload} 
                                    disabled={isUploading} 
                                />
                            </form>
                        </div>

                        <div class="mt-3">
                            {#if !isEditing}
                                <h2 class="fw-bold mb-0">{profile.nickname}</h2>
                                <p class="text-muted small">@{profile.username}</p>
                                
                                <div class="text-start bg-light p-3 rounded-3 my-4">
                                    <label class="fw-bold small text-muted text-uppercase d-block mb-1">Bio</label>
                                    <p class="mb-0">{profile.bio || '自己紹介無し'}</p>
                                </div>
                                
                                <div class="d-grid gap-2">
                                    <button class="btn btn-dark fw-bold btn-lg shadow-sm" onclick={() => isEditing = true}>
                                        プロフィール編集
                                    </button>
                                </div>
                            {:else}
                                <form method="POST" action="?/updateProfile" class="text-start mt-4" use:enhance={() => {
                                    return async ({ result }) => {
                                        if (result.type === 'success') location.reload();
                                        else alert('수정 실패');
                                    };
                                }}>
                                    <div class="mb-3">
                                        <label for="nickname" class="form-label fw-bold small text-muted">ニックネーム</label>
                                        <input type="text" id="nickname" name="nickname" class="form-control" value={profile.nickname} required />
                                    </div>
                                    <div class="mb-3">
                                        <label for="bio" class="form-label fw-bold small text-muted">自己紹介</label>
                                        <textarea id="bio" name="bio" class="form-control" rows="3">{profile.bio || ''}</textarea>
                                    </div>
                                    <div class="d-flex gap-2">
                                        <button type="submit" class="btn btn-primary flex-grow-1 fw-bold">セーブ</button>
                                        <button type="button" class="btn btn-outline-secondary flex-grow-1" onclick={() => isEditing = false}>取消</button>
                                    </div>
                                </form>
                            {/if}
                        </div>

                        <div class="mt-4 border-top pt-3">
                            <button class="btn btn-link text-muted text-decoration-none small" onclick={() => history.back()}>
                                ← 戻る
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    {/if}
</div>

<style>
    :global(body) { background-color: #f8f9fa; }
    .object-fit-cover { object-fit: cover; }
</style>