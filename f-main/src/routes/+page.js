let columns = [
  { name: 'id', width: '60px' },
  { name: 'タイトル', width: '' }, // 너비 미지정 (유연하게 늘어남)
  { name: '作成者', width: '100px' },
  { name: '日付', width: '80px' }
];
/*
export const load = async ( { data }) => {
  let boards = data.boards?.slice(0, 10) || [];
  let chatttingRooms = data.chatRooms?.slice(0, 10) || [];

  return {
    boards: boards,
    chattingRooms: chatttingRooms,
    columns: columns
  }
}
  */