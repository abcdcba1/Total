import { style } from "$lib/accounts/accountsStyle";

const registerFields = [0, 1, 2, 3].map(i => ({
  content: ['ID', 'パスワード', 'Eメール', 'ニックネーム'][i],
  style: {
    type: style.type[i],
    class: style.class,
    id: style.id[i],
    name: style.name[i],
    placeholder: style.placeholder[i],
    required: style.required
  }
}));

export const load = () => {
  return {
    registerFields
  }
};