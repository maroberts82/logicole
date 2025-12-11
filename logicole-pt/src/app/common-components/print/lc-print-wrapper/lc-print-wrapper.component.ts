import { Component, OnInit, OnChanges, AfterViewInit, OnDestroy, ViewChild, ViewContainerRef, Input, ComponentRef, ComponentFactoryResolver, Compiler, ChangeDetectorRef } from '@angular/core';

@Component({
  template: `<div #target></div>`,
  selector: 'lc-print-wrapper',
})
export class LcPrintWrapperComponent implements OnInit, OnChanges, AfterViewInit, OnDestroy {

  // @ts-ignore
  @ViewChild('target', { read: ViewContainerRef }) public target;
  @Input() public componentType;
  private cmpRef: ComponentRef<any>;
  private isViewInitialized = false;


  constructor(private componentFactoryResolver: ComponentFactoryResolver,
              private compiler: Compiler,
              private cdRef: ChangeDetectorRef) { }

  private updateComponent() {
    if (!this.isViewInitialized) {
      return;
    }
    if (this.cmpRef) {
      this.cmpRef.destroy();
    }

    const factory = this.componentFactoryResolver.resolveComponentFactory(this.componentType);
    this.cmpRef = this.target.createComponent(factory);
    this.cdRef.detectChanges();
  }

  public ngOnInit(): void {
  }

  public ngOnChanges() {
    this.updateComponent();
  }

  public ngAfterViewInit() {
    this.isViewInitialized = true;
    this.updateComponent();
  }

  public ngOnDestroy() {
    if (this.cmpRef) {
      this.cmpRef.destroy();
    }
  }
}
