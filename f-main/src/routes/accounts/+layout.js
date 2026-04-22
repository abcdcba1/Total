export const load = ( { } ) => {
  const accountsPage = {
    "/tokens/login": [
      "ログイン", 
      "会員情報가覚えられない方は", 
      "/"
    ],
    "/accounts/join": [
      "会員登録", 
      "既に会員登録された方", 
      "/tokens/login"
    ],
    "/accounts/password": [
      "",
      "戻る",
      "/"
    ],
    "/accounts/me": [
      "",
      "戻る",
      "/"
    ],
  };

  return { accountsPage: accountsPage };
}