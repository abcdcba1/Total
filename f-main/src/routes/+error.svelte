<script>
  import { page } from '$app/state';
</script>

<svelte:head>
  <title>エラー</title>
</svelte:head>

<div class="error-container">
  <h1>エラー発生😵</h1>
  
  <div class="status-box">
    <span class="status">{page.status}</span>
    <p class="message">{page.error?.message}</p>
  </div>

  <a href="/" class="home-btn">エントリーポイントに戻る</a>
</div>

<style>
  .error-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100vh;
    text-align: center;
    font-family: sans-serif;
  }
  .status {
    font-size: 5rem;
    font-weight: bold;
    color: #ff3e00;
  }
  .message {
    font-size: 1.5rem;
    color: #666;
  }
  .home-btn {
    margin-top: 2rem;
    padding: 10px 20px;
    background-color: #ff3e00;
    color: white;
    text-decoration: none;
    border-radius: 5px;
  }
</style>