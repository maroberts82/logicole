import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {SpecialCharacter} from '@lc-maintenance-procedure-models';

@Component({
  selector: 'lc-special-character-select',
  templateUrl: './special-character-select.component.html'
})
export class SpecialCharacterSelectComponent implements OnInit {

  @Input()
  public targetId: string;
  @Input()
  public value: string;
  @Input()
  public specialCharacters: SpecialCharacter[];
  @Output()
  public valueChange: EventEmitter<string> = new EventEmitter<string>();

  private inputElement: HTMLInputElement;
  private cursor: number;

  public ngOnInit(): void {
    if (!this.targetId) {
      console.error(`lc-special-character-select: targetId not set`);
    }
  }

  public onClick(): void {
    this.inputElement = document.getElementById(this.targetId) as HTMLInputElement;

    if (this.inputElement && this.inputElement.selectionStart >= 0) {
      this.cursor = this.inputElement.selectionStart;
    }
  }

  public onSpecialCharacter(character: SpecialCharacter) {
    this.value = this.value ? this.value : '';
    this.cursor = this.cursor >= 0 ? this.cursor : this.value.length;
    this.insertCharacter(character);
    this.cursor = this.cursor == this.value.length ? this.value.length : this.cursor + 1;
    this.valueChange.emit(this.value);
    this.inputElement?.focus();
    setTimeout(() => {
      this.inputElement?.setSelectionRange(this.cursor, this.cursor);
    }, 50);
  }

  private insertCharacter(character: SpecialCharacter): void {
    this.value = this.value.slice(0, this.cursor) + character.symbol + this.value.slice(this.cursor);
  }
}
