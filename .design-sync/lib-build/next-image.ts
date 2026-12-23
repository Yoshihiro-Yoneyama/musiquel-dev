// Next.js の外でまとめると、default import が CommonJS の exports 全体になるので、中の部品を取り出す
import image from "../../web/node_modules/next/image.js";

export default (image as unknown as { default?: typeof image }).default ?? image;
