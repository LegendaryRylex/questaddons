# Quest Addons

Editor tools for FTB Quests. Client-side only: edits go through FTB Quests' own editor packets, so nothing is needed on the server.

Requires NeoForge for Minecraft 1.21.1 and FTB Quests 2101.1.40 or newer.

## Keybinds

All unbound by default. Set them in Controls under "Quest Addons". Editing keybinds need edit mode.

| Keybind | What it does |
|---|---|
| Box Select | Hold and drag to select quests with a box. |
| Move Selection | Hold and left-click a quest or chapter image to pick up the selection and move it. The clicked object joins the selection. Images with Lock Position stay put. |
| Toggle Optional | Press over a task to make it optional or required. Hold and right-click a quest to toggle the quest. |
| Smart Filter | Gives an FTB Filter System smart filter matching an open quest's item tasks, or your hotbar from the inventory (the whole inventory with Shift). Creative only, needs FTB Filter System. |
| Split View | Opens a second chapter side by side. Both halves are editable, and the split survives a trip to the recipe viewer. Press again to close. |
| Split View Stacked | Same, with one chapter above the other. |
| JSON Fixer | Runs the description editor's JSON Fixer. |
| Insert Keybind, Command Link, Copy Link, Font, Inline Image, Side Image, GuideMe Link, Patchouli Link | Opens that insert button in the description editor. GuideMe Link and Patchouli Link need their mod. |

## Quest book

- Placing or moving quests snaps to a 0.5 grid, whatever the Grid Scale.
- Numpad Enter works wherever Enter does.
- A Search Quests button in the quest book's side buttons opens the quest search, alongside its keybind.
- The quest object picker also searches by ID, with or without the leading `#`, and by quest descriptions and subtitles, matching every word you type in any order.
- Quest search opens in a wider window, with a second line under each result showing its chapter and the part of the description that matched, with your words highlighted. Title matches come before description matches, and a result count sits beside the title.
- Quest search with an empty box lists your recent picks and the open chapter's quests first. The arrow keys move through the results and Enter opens the highlighted one.
- Clicking an item task, item line or recipe link for a fluid bucket opens the recipes that make the fluid instead of the bucket's. With a recipe type or recipe set on it, it opens that one, whether it makes the bucket or the fluid.
- Right-clicking a selected quest offers Change Shape for all, which sets one shape on every selected quest.
- Clicking a quest in the Claim Rewards list opens it in the quest book.
- Item and fluid names in quest text show the item or fluid icon in their tooltip.

## Description editor

- **JSON Fixer**, next to Convert to JSON, repairs every broken JSON text line: missing or extra brackets, trailing or missing commas, single or curly quotes, unquoted keys, stray quotes in text, miscased colour names, string booleans, click and hover events in the newer snake_case format, text holding a pasted copy of its own element, click and hover events that do nothing, and a link, tooltip, shift-click text or style split across two copies of the same text. A link or tooltip on empty text moves to the text after it. Formatting codes inside JSON text, such as `&d` or `&#FF8800`, become JSON styles. FTB Quests' item, fluid, image and page break lines are checked and repaired as well. Item and fluid names and recipe links from older Quest Addons versions become FTB Quests recipe links. Lines it can't repair are listed and the cursor jumps to the first.
- **Insert buttons** add a text element as JSON at the cursor. A plain text line becomes JSON with its colours kept. Links and tooltips wrap the selection, also inside a JSON element's text, where only the selected part takes the new style. FTB Quests' own URL, quest link and hover text buttons wrap the selection the same way. The buttons sit in the toolbar's free space and move to a second row when the window is narrow.
  - Keybind: a searchable list of every keybind, bound or not. Each player sees their own key in yellow, with the default on hover.
  - Command Link and Copy Link: a link that runs a command or copies text.
  - Font: any loaded font, from a list that previews each one.
  - GuideMe Link and Patchouli Link: pick a page or entry to add a `docs:` link to it (needs FTB XMod Compat in game).
- **Recipe Type** and **Recipe ID** in FTB Quests' item and fluid settings list only what makes that item or fluid (for a bucket, also its fluid). Recipe Type shows each type with its machine's icon, and Recipe ID shows only the recipes of the chosen type. Leave Recipe ID empty to link the whole type. Needs JEI.

## Images in text

- An `{image:...}` tag on a line with text sits inline like a word, and the line grows to fit it. Several can share a line. It works inside JSON text as `{"text": "{image:...}"}`.
- `align:left` or `align:right` puts it beside its paragraph, with the text wrapping around it.
- `valign:top`, `valign:center` or `valign:bottom` sets a side image's position in its paragraph.
- `keep_aspect:true` fits the image inside its width and height without stretching it.
- `{image:item:minecraft:diamond ...}` draws an item or block as it looks in an inventory, with its tooltip on hover and its recipes on click.
- Hover text and click actions work as they do on a whole-line image.
- They show in the description editor's Live Preview too.
- Insert Inline Image adds an image, item or block at the cursor at text height. Insert Side Image puts one left or right of the cursor's paragraph, at its top, middle or bottom, and adds placeholder text on an empty line.

## Quest windows

- Dragging a quest window by its title bar floats it. Floating windows stay open while you use the book, so several quests can be open at once. Each has its own close button, clicking one brings it to the front, and they reopen where you left them. Closing the book keeps them: they come back with it until you close them yourself or leave the world.
- The lock button in the header floats a docked window in place, or docks a floating one.
- Picking a quest from View Dependants opens it in a floating window beside the current one.

## Dependencies

- Right-clicking the View Dependencies arrow moves the window to the right edge and outlines its dependencies: quests in the current chapter, the chapter list entry of another chapter holding one, or the chapter group when it is collapsed. Right-click again to clear.
- A quest with unfinished dependencies opens with a Dependencies panel listing each one with its icon and tasks. Left-clicking the arrow shows or hides it.
- With more than one dependency, a Show button switches the list between Pending, Completed and All.
- For a quest with more than one dependency, the Dependencies panel shows how many it needs and how many are done under its title, such as "Needs 2 of 5 dependencies completed, 1 done". It starts on Pending when the panel opens by itself, and on All when you open it.
- Done dependencies are ticked and shrink to their title. Clicking a dependency or one of its tasks opens it in a floating window, and a chapter dependency switches to that chapter. Right-clicking a dependency or task moves the book to that quest and opens it there. Quests that hide their details show no tasks, and hidden quests are only counted.

## Pinned Quests

- Shows each quest's and task's icon beside its progress.
- Drags by its title bar in the quest book, any container screen and JEI's recipe screens. The spot you pick is used everywhere, over the world too. Right-clicking the title bar resets it.
- Clicking a quest opens it, and clicking a task does what it does in the quest window. JEI's keys work on a pinned item task. Items its unfinished tasks ask for are highlighted in an open container.
- With NEI Features for JEI, its keys work on a pinned item task and any item in the quest book: bookmark (A), chat link (Ctrl + L), pull from containers (V), autocraft (Shift + C), and copy the name, ID or tags (Ctrl + C, Ctrl + X, Ctrl + D). On a pinned task, Ctrl + A, Ctrl + L and V use the amount the task still needs. In edit mode the quest book keeps its own Ctrl keys.
