export interface IHelpWindow {
  hcOpenInWindow: boolean;
  hide();
  focusContent();
  focusNav();
  focusTop();
  shiftHorizontal(x: number);
  shiftVertical(y: number);
  adjustWidth(w: number);
  adjustHeight(h: number);
}
