import { style } from "$lib/tokens/tokensStyle";

const loginFields = [0, 1].map(i => ({
  content: ['ID', 'パスワード'][i],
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
    loginFields
  }
};