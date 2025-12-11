import {Directive, ElementRef, Input} from '@angular/core';

@Directive()
// tslint:disable-next-line:directive-class-suffix
export abstract class FormInputsBase {
  @Input() public isReadOnly: boolean;
  @Input() public charLimit: number;
  @Input() public lcValue: string;

  protected onPaste($event: ClipboardEvent, element: ElementRef) {
    if ($event.clipboardData && !this.isReadOnly) {
      // prevent paste operation, then manually get the data and emit the change.  If not, then data is applied twice
      $event.preventDefault();

      let pastedVal: string = $event.clipboardData.getData('text');
      if (pastedVal.length > this.charLimit) {
        pastedVal = pastedVal.substring(0, this.charLimit);
      }

      if (this.lcValue) {
        const selectionStart: number = element.nativeElement.selectionStart as number;
        const selectionEnd: number = element.nativeElement.selectionEnd as number;
        if (selectionEnd > selectionStart) {
          this.lcValue = this.lcValue.substring(0, selectionStart) + this.lcValue.substring(selectionEnd);
        }
      }

      // Insert pasted text at cursor position
      const cursorPosition = element.nativeElement.selectionStart as number;
      if (!this.lcValue) {
        this.lcValue = pastedVal;
      } else {
        // Insert pasted text at cursor position
        this.lcValue = [this.lcValue.slice(0, cursorPosition), pastedVal, this.lcValue.slice(cursorPosition)].join('');
      }
      this.emitChange();
    }
  }

  protected abstract emitChange();
}
