import {Component, ElementRef, EventEmitter, HostListener, Input, OnDestroy, OnInit, Output} from '@angular/core';

@Component({
  selector: 'lc-context-menu',
  templateUrl: './lc-context-menu.component.html',
  styleUrls: ['lc-context-menu.component.scss']
})
export class LcContextMenuComponent implements OnInit, OnDestroy {

  @Input() public menuItems: Array<string>;

  @Output() public menuItemSelected = new EventEmitter();

  public showContextMenu: boolean = false;
  public contextMenuEvent: any;

  private contextMenuHandler: any;

  @HostListener('document:click')
  public clickOutside() {
    this.showContextMenu = false;
  }

  @HostListener('document:contextmenu')
  public contextMenuOutside() {
    this.showContextMenu = false;
  }

  constructor(private elementRef: ElementRef) {

  }

  public ngOnInit(): void {
    this.contextMenuHandler = (event) => {
      this.contextMenuEvent = event;
      this.showContextMenu = true;

      event.preventDefault();
      event.stopImmediatePropagation();
    };

    const parent: Node = this.elementRef.nativeElement.parentElement;
    parent.addEventListener('contextmenu', this.contextMenuHandler);
  }

  public ngOnDestroy(): void {
    const parent: Node = this.elementRef.nativeElement.parentElement;
    parent.removeEventListener('contextmenu', this.contextMenuHandler);
  }

  public outputMenuItemSelected(contextMenuValue: string, position: number): void {
    this.menuItemSelected.emit({
      'contextMenuEvent': this.contextMenuEvent,
      'contextMenuValue': contextMenuValue,
      'contextMenuPosition': position
    });
  }
}
