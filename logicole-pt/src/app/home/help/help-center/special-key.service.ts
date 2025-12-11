import { Injectable } from '@angular/core';
import {fromEvent, Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {IHelpWindow} from './i-help-window';
import {HelpCenterService} from './help-center.service';

@Injectable({
  providedIn: 'root'
})
export class SpecialKeyService {
  public static checkFocusInterval: number = 500;

  private helpCenterComponent: IHelpWindow;
  private intervalId: any;
  private focusElem;
  private hcFocusElem;
  private nonHcFocusElem;
  private hotKeyFuncHash: {[key: string]: Function} = {};
  private repeatingFuncHash: {[key: string]: Function} = {};
  public destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private helpCenterService: HelpCenterService) {
    this.registerHotKeyFunctions();

    fromEvent(document, 'keydown').pipe(takeUntil(this.destroy$)).subscribe(($event) => {
      const keyKey = this.getKeyboardEventKey($event);
      if (this.repeatingFuncHash[keyKey]) {
        this.repeatingFuncHash[keyKey]();
      }
    });

    fromEvent(document, 'keyup').pipe(takeUntil(this.destroy$)).subscribe(($event) => {
      const keyKey = this.getKeyboardEventKey($event);
      if (this.hotKeyFuncHash[keyKey]) {
        this.hotKeyFuncHash[keyKey]();
      }
    });

    this.intervalId = setInterval(() => {
      if (document.activeElement !== this.focusElem) {
        this.recordCurrentFocus();
      }
    }, SpecialKeyService.checkFocusInterval);
  }

  private getKeyboardEventKey($event) {
    const e: KeyboardEvent = <KeyboardEvent>$event;
    return e.shiftKey + '.' + e.ctrlKey + '.' + e.altKey + '.' + e.key;
  }

  public registerComponent(comp: IHelpWindow) {
    this.helpCenterComponent = comp;
  }

  private recordCurrentFocus() {
    this.focusElem = document.activeElement;
    if (this.focusElem && (this.focusElem.tagName === 'BODY')) {
      // REST calls seem to cause document.activeElement to indicate the body element even when
      // another element on the page is showing focus.  This cause us to incorrectly determine
      // whether or not the active element is in the HC or not.
      // Therefore, ignore if document.activeElement is 'BODY'
      return;
    }
    if (this.isFocusInHelp()) {
      this.hcFocusElem = this.focusElem;
    } else {
      this.nonHcFocusElem = this.focusElem;
    }
  }

  private toggleHelpFocus() {
    if (document.activeElement !== this.focusElem) {
      this.recordCurrentFocus();
    }

    if (!this.helpCenterComponent.hcOpenInWindow && !this.helpCenterService.standAlone) {
      // Open Help Center and focus there
      this.helpCenterService.openHelp(false);
    } else if (this.isFocusInHelp()) {
      // Return focus to where it was before it shifted to Help Center.
      if (this.nonHcFocusElem) {
        this.nonHcFocusElem.focus();
      }
    } else {
      // Return focus to where it was last in Help Center.
      if (this.hcFocusElem) {
        this.hcFocusElem.focus();
      }
    }
  }

  private isFocusInHelp(): boolean {
    if (this.helpCenterComponent) {
      let tempElem = this.focusElem;
      while (tempElem) {
        if (tempElem.id === 'lc-hc') {
          return true;
        } else
          tempElem = tempElem.parentElement;
      }
    }
    return false;
  }

  private registerHotKeyFunctions() {
    // alt-h = toggle between Help Center and LogiCole feature
    this.addFunction(false, false, true, 'h',false, () => {
      if (this.helpCenterComponent) {
        this.toggleHelpFocus();
      }
    });

    // alt-x = if Help Center is in focus, close it
    this.addFunction(false, false, true, 'x',false, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.hide();
      }
    });

    // alt-c = if Help Center is in focus, jump focus to Help Center content
    this.addFunction(false, false, true, 'c',false, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.focusContent();
      }
    });

    // alt-n = if Help Center is in focus, jump focus to Help Center navigation
    this.addFunction(false, false, true, 'n',false, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.focusNav();
      }
    });

    // alt-t = if Help Center is in focus, jump focus to top of Help Center
    this.addFunction(false, false, true, 't',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.focusTop();
      }
    });


    // shift-ctrl-alt-arrowRight = if Help Center is in focus, shift Help Center right
    this.addFunction(true, true, true, 'ArrowRight',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.shiftHorizontal(10);
      }
    });

    // shift-ctrl-alt-arrowLeft = if Help Center is in focus, shift Help Center left
    this.addFunction(true, true, true, 'ArrowLeft',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.shiftHorizontal(-10);
      }
    });

    // ctrl-alt-arrowRight = if Help Center is in focus, make it narrower
    this.addFunction(false, true, true, 'ArrowRight',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.adjustWidth(10);
      }
    });

    // ctrl-alt-arrowLeft = if Help Center is in focus, make it wider
    this.addFunction(false, true, true, 'ArrowLeft',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.adjustWidth(-10);
      }
    });



    // shift-ctrl-alt-arrowUp = if Help Center is in focus, shift Help Center up
    this.addFunction(true, true, true, 'ArrowUp',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.shiftVertical(-10);
      }
    });

    // shift-ctrl-alt-arrowDown = if Help Center is in focus, shift Help Center down
    this.addFunction(true, true, true, 'ArrowDown',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.shiftVertical(10);
      }
    });

    // ctrl-alt-arrowRight = if Help Center is in focus, make it shorter
    this.addFunction(false, true, true, 'ArrowDown',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.adjustHeight(-10);
      }
    });

    // ctrl-alt-arrowLeft = if Help Center is in focus, make it taller
    this.addFunction(false, true, true, 'ArrowUp',true, () => {
      if (this.isFocusInHelp()) {
        this.helpCenterComponent.adjustHeight(10);
      }
    });
  }

  private addFunction(shift: boolean, ctrl: boolean, alt: boolean, key: string, repeatWhileDown: boolean, foo: Function) {
    this.hotKeyFuncHash[shift + '.' + ctrl + '.' + alt + '.' + key] = foo;
    if (repeatWhileDown) {
      this.repeatingFuncHash[shift + '.' + ctrl + '.' + alt + '.' + key] = foo;
    }
  }
}
