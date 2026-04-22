  import { goto } from '$app/navigation';
  import { page } from '$app/state';

  // 1. 부모로부터 데이터를 받아옵니다.
  let { data } = $props();
  let allPosts = $derived(data.boards || []);
  
  // 2. [핵심] 현재 페이지를 URL에서 읽어옵니다. (없으면 1)
  // $page.url이 변하면 이 값도 자동으로 반응하여 바뀝니다.
  let currentPage = $derived(Number($page.url.searchParams.get('page')) || 1);
  
  const itemsPerPage = 10;
  let totalPages = $derived(Math.ceil(allPosts.length / itemsPerPage));

  // 3. 현재 페이지에 맞는 포스트 계산
  let paginatedPosts = $derived(
    allPosts.slice((currentPage - 1) * itemsPerPage, currentPage * itemsPerPage)
  );

  const goToPage = (pageNumber) => {
    if (pageNumber >= 1 && pageNumber <= totalPages) {
      // 4. [핵심] 단순히 변수값을 바꾸는 게 아니라 URL을 이동시킵니다.
      // 이 방식은 새로고침/뒤로가기/링크공유를 완벽하게 지원합니다.
      goto(`?page=${pageNumber}`, { 
        keepFocus: true, 
        noScroll: false 
      });
      
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  };