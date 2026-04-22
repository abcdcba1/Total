<script>
    import { onMount } from 'svelte';
    import { browser } from '$app/environment';
    import { enhance } from '$app/forms';
    import { deserialize } from '$app/forms';
    import { invalidateAll } from '$app/navigation';

    let { data, form: actionResult } = $props();

    let map = $state(null);
    let isModalOpen = $state(false);
    let modalMode = $state('create'); 
    let selectedData = $state({ id: '', rating: 5, description: '', lat: 0, lng: 0 });

    const PUBLIC_SPRING_API_URLL = data.PUBLIC_SPRING_API_URLL;

    // 모달 열기 함수 (수정 시 기존 데이터를 채워서 열기)
    const openEditModal = async (id) => {
    try {
        const formData = new FormData();
        formData.append('id', id);

        const res = await fetch('?/getDetail', {
            method: 'POST',
            body: formData,
            headers: { 'x-sveltekit-action': 'true' }
        });

        // 1. 응답 데이터 역직렬화
        const actionResult = deserialize(await res.text());

        // 2. SvelteKit 액션은 결과를 'data' 필드 안에 담아서 보냅니다.
        if (actionResult.type === 'success' && actionResult.data.success) {
            const detail = actionResult.data.detail; // 서버에서 보낸 detail 데이터 추출
            
            selectedData = { 
                id: detail.id, 
                rating: detail.rating, 
                description: detail.description,
                img: detail.img,
                lat: detail.lat, 
                lng: detail.lng,
                userId: detail.userId,
                nickname: detail.nickname,
                url: detail.url || ''
            };
            
            modalMode = 'edit';
            isModalOpen = true;
        } else {
            alert("失敗");
        }
    } catch (err) {
        console.error('Fetch error:', err);
    }
};

    // 직접 삭제 처리 함수
    const handleDelete = async (id) => {
        if (!confirm('本当に削除しますか')) return;

        try {
            const formData = new FormData();
            formData.append('id', id);

            const response = await fetch('?/delete', {
                method: 'POST',
                body: formData,
                // SvelteKit이 이 요청을 Action으로 인식하게 하는 헤더
                headers: { 'x-sveltekit-action': 'true' }
            });

            // 1. 응답 데이터를 SvelteKit 형식으로 파싱
            const result = deserialize(await response.text());

            // 2. 결과 타입에 따른 후처리
            if (result.type === 'success') {
                alert("削除しました");
                window.location.reload();
            }
            else {
                alert("削除失敗");
                console.error(result.error);
            }
        } catch (err) {
            console.error('Delete error:', err);
        }
    };

    onMount(async () => {
        const L = await import('leaflet');
        const bounds = L.latLngBounds(L.latLng(-90, -180), L.latLng(-60, 180));
        
        map = L.map('map', {
            center: [-75, 0],
            zoom: 3,
            minZoom: 2,
            maxZoom: 8,
            maxBounds: bounds,
            maxBoundsViscosity: 1.0
        });

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map);

        map.on('contextmenu', (e) => {
            modalMode = 'create';
            selectedData = { 
                id: '', rating: 5, description: '', 
                lat: Number(e.latlng.lat.toFixed(6)), 
                lng: Number(e.latlng.lng.toFixed(6)) 
            };
            isModalOpen = true;
        });

        renderMarkers(L);
    });

    function renderMarkers(L) {
        if (!data.evals || !map) return;

        const groups = {};
        data.evals.forEach(loc => {
            const key = `${Number(loc.lat).toFixed(6)},${Number(loc.lng).toFixed(6)}`;
            if (!groups[key]) groups[key] = [];
            groups[key].push(loc);
        });

        Object.values(groups).forEach(group => {
            const first = group[0];
            const marker = L.marker([first.lat, first.lng]).addTo(map);
            const container = document.createElement('div');
            container.style.cssText = 'min-width:280px; max-height:450px; overflow-y:auto;';

            let html = `
                <div style="font-weight:bold; border-bottom:2px solid #001b35; margin-bottom:10px; padding-bottom:5px; display:flex; justify-content:space-between; align-items:center;">
                    <span>📍 기록 (${group.length}개)</span>
                    <button class="btn-add-here" data-lat="${first.lat}" data-lng="${first.lng}" 
                        style="background:#28a745; color:white; border:none; padding:4px 8px; border-radius:4px; cursor:pointer; font-size:0.7rem;">
                        + 추가
                    </button>
                </div>`;
            
            group.forEach(loc => {
                const isOwner = String(data.currentUserId) === String(loc.userId);
                const stars = '⭐'.repeat(loc.rating || 0);   
                let postImageUrl = loc.img || '';

                html += `
                    <div class="eval-card" style="margin-bottom:15px; padding:12px; background:#f8f9fa; border-radius:10px; border:1px solid #e9ecef;">
                        ${postImageUrl ? `<img src="${postImageUrl}" style="width:100%; border-radius:6px; margin-bottom:8px;" />` : ''}
                        <div style="display:flex; justify-content:space-between; align-items:center;">
                            <strong style="color:#001b35;">${loc.nickname || '익명'}</strong>
                            <span style="color:#f39c12; font-size:0.8rem;">${stars}</span>
                        </div>
                        <p style="font-size:0.85rem; color:#444; margin:8px 0; line-height:1.5;">${loc.description || ''}</p>
                        
                        ${isOwner ? `
                            <div style="display:flex; gap:5px; justify-content:flex-end; border-top:1px solid #dee2e6; padding-top:8px; margin-top:5px;">
                                <button class="action-edit" data-id="${loc.id}" 
                                    style="background:#001b35; color:white; border:none; padding:4px 10px; border-radius:4px; cursor:pointer; font-size:0.75rem;">
                                    수정
                                </button>
                                <button class="action-delete" data-id="${loc.id}" 
                                    style="background:#dc3545; color:white; border:none; padding:4px 10px; border-radius:4px; cursor:pointer; font-size:0.75rem;">
                                    삭제
                                </button>
                            </div>` : ''}
                    </div>`;
            });

            container.innerHTML = html;
            marker.bindPopup(container);

            marker.on('popupopen', () => {
                // 추가 버튼
                container.querySelector('.btn-add-here').onclick = (e) => {
                    modalMode = 'create';
                    selectedData = { id: '', rating: 5, description: '', lat: e.target.dataset.lat, lng: e.target.dataset.lng };
                    isModalOpen = true;
                    map.closePopup();
                };

                // 수정 버튼: 모달 열기
                container.querySelectorAll('.action-edit').forEach(btn => {
                    btn.onclick = () => {
                        openEditModal(btn.dataset.id);
                        map.closePopup();
                    };
                });

                // 삭제 버튼: 즉시 삭제 절차 진행
                container.querySelectorAll('.action-delete').forEach(btn => {
                    btn.onclick = () => {
                        handleDelete(btn.dataset.id);
                    };
                });
            });
        });
    }
</script>

<svelte:head>
    <title>マップ</title>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
</svelte:head>

<div id="map" style="height: 100vh; width: 100%;"></div>

{#if isModalOpen}
<div class="modal-overlay">
    <div class="modal-content">
        <h3 style="margin-top:0; color:#001b35;">{modalMode === 'edit' ? '기록 수정하기' : '새 장소 등록'}</h3>
        
        <form method="POST" action="?/insert_update" use:enhance={() => {
            return async ({ result, invalidateAll, update}) => {
                if (result.type === 'success' || result.type === 'redirect') {
                    isModalOpen = false;
                    window.location.reload();
                } else {
                    alert('저장에 실패했습니다.');
                }
            };
        }} enctype="multipart/form-data">
            
            <input type="hidden" name="id" value={selectedData.id} />
            <input type="hidden" name="lat" value={selectedData.lat} />
            <input type="hidden" name="lng" value={selectedData.lng} />

            <div class="form-group">
                <label for="rating">星</label>
                <select name="rating" id="rating" bind:value={selectedData.rating}>
                    {#each [5,4,3,2,1] as star}
                        <option value={star}>{'⭐'.repeat(star)} ({star}個)</option>
                    {/each}
                </select>
            </div>

            <div class="form-group">
                <label for="description">内容</label>
                <textarea name="description" id="description" bind:value={selectedData.description} placeholder="記録..." required></textarea>
            </div>

            <div class="form-group">
                <label for="placeImage">장소 사진</label>
                <input type="file" name="placeImage" id="placeImage" accept="image/*" />
            </div>
            
            {#if modalMode === 'edit'}
                <div style="margin-bottom:15px;">
                    <label style="font-size:0.85rem; color:#666; cursor:pointer;">
                        <input type="checkbox" name="imgDelete" value="true" /> 既存イメージ削除
                    </label>
                </div>
            {/if}

            <div class="btn-group">
                <button type="button" class="btn btn-close" onclick={() => (isModalOpen = false)}>취소</button>
                <button type="submit" class="btn btn-save">{modalMode === 'edit' ? '修正完了' : 'セーブ'}</button>
            </div>
        </form>
    </div>
</div>
{/if}

