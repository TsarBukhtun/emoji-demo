export interface Emoji {
  group: string;
  name: string;
  liked?: boolean | undefined
  category: string;
  uniCodes: string[];
  htmlCodes: string[];
}