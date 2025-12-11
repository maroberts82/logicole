import {Directive, ViewContainerRef} from '@angular/core';

@Directive({
  selector: '[lcVpContent]'
})
export class VpContentDirective {
  constructor(public viewContainerRef: ViewContainerRef) {
  }
}
