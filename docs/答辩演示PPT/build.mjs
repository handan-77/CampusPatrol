export default async ({ slidep }) => {
  const deck = await slidep.open("build.pptx");
  for (let i = 1; i <= 13; i++) {
    const name = `slides/${String(i).padStart(2, "0")}.slide`;
    await deck.page.append({ dslFile: name });
    console.error("appended", name);
  }
};
