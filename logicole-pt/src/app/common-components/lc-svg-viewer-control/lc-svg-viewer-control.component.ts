import {Component, ElementRef, EventEmitter, HostListener, Input, OnChanges, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {DomSanitizer, SafeHtml} from '@angular/platform-browser';
import * as svgPanZoom from 'svg-pan-zoom';
import Instance = SvgPanZoom.Instance;
import Options = SvgPanZoom.Options;
import Sizes = SvgPanZoom.Sizes;
import Point = SvgPanZoom.Point;

@Component({
  selector: 'lc-svg-viewer-control',
  templateUrl: './lc-svg-viewer-control.component.html'
})
export class LcSvgViewerControlComponent implements OnInit, OnChanges, OnDestroy {

  @ViewChild('mainSvgContainer') public mainSvgContainer: ElementRef;

  @Input() public height: string;
  @Input() public width: string;
  @Input() public svgContents: string;
  @Input() public mainSvgOptions: Options = {
    zoomEnabled: true,
    controlIconsEnabled: true,
    fit: true,
    center: true,
    maxZoom: 20
  };

  @Output() public lcSvgLoaded = new EventEmitter<any>();

  public safeSvgContents: SafeHtml;
  public mainSvg: Instance;
  public isInitialized: boolean = false;

  constructor(private sanitizer: DomSanitizer) {

  }

  @HostListener('window:resize')
  public resizeEvent(): void {
    this.onSizeChanged();
  }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy();
  }

  public ngOnChanges(): void {
    if (this.svgContents && !this.isInitialized) {
      this.safeSvgContents = this.sanitizer.bypassSecurityTrustHtml(this.svgContents);

      setTimeout(() => {
        this.mainSvgContainer.nativeElement.children[0].setAttribute('height', this.height);
        this.mainSvgContainer.nativeElement.children[0].setAttribute('width', this.width);
        this.mainSvgContainer.nativeElement.children[0].classList.add('border', 'border-dark');

        this.mainSvg = svgPanZoom(this.mainSvgContainer.nativeElement.children[0], this.mainSvgOptions);

        if (this.mainSvg && this.mainSvgContainer && this.mainSvgContainer.nativeElement
          && this.mainSvgContainer.nativeElement.clientWidth && this.mainSvgContainer.nativeElement.clientHeight) {
          this.isInitialized = true;
          this.lcSvgLoaded.emit();
        }
      });
    }
  }

  public zoomToElementId(elementId: string): void {
    const element: any = document.getElementById(elementId);
    this.zoomToElement(element);
  }

  public zoomToElement(element: any): void {
    const viewbox: DOMRect = element.getBBox();
    this.zoomToViewBox(viewbox);
  }

  public zoomToViewBox(viewbox: SVGRect): void {
    // Calculate the zoom scale
    const realZoom: number = this.mainSvg.getSizes().realZoom;
    const widthScale: number = this.mainSvg.getSizes().width / viewbox.width / realZoom;
    const heightScale: number = this.mainSvg.getSizes().height / viewbox.height / realZoom;
    const zoomScale: number = Math.min(widthScale, heightScale);

    // Calculate the pan coordinates
    const svgElement: any = this.mainSvgContainer.nativeElement.children[0];
    const point: any = svgElement.createSVGPoint();
    point.x = -((viewbox.x + viewbox.width / 2) * realZoom) + (this.mainSvg.getSizes().width / 2);
    point.y = ((viewbox.y + viewbox.height / 2) * realZoom) + (this.mainSvg.getSizes().height / 2);

    this.mainSvg.pan(point);

    this.mainSvg.zoom(zoomScale);
  }

  public zoomBy(scale: number): void {
    this.mainSvg.zoomBy(scale);
  }

  public showLayers(layerIds: string[]): void {
    const allLayers = [];
    const displayedLayers = [];

    const groups: NodeListOf<SVGGElement> = this.getSvgLayerElements();

    for (let i: number = 0; i < groups.length; i++) {
      const group: any = groups[i];

      allLayers.push(group);

      if (layerIds.indexOf(group.getAttribute('label')) > -1) {
        displayedLayers.push(group);
      }
    }

    allLayers.forEach((layer) => {
      layer.style.display = 'none';
    });

    if (layerIds && layerIds.length > 0) {
      displayedLayers.forEach((layer) => {
        layer.style.display = 'block';
      });
    }
  }

  public getSvgLayerElements(): NodeListOf<SVGGElement> {
    const groups: NodeListOf<SVGGElement> = document.querySelectorAll('[groupmode="layer"]');
    return groups;
  }

  public getSvgLayerNames(): Array<string> {
    const layerNameList: Array<string> = [];
    const groupElements: NodeListOf<SVGGElement> = this.getSvgLayerElements();
    for (let i: number = 0; i < groupElements.length; i++) {
      const element: SVGElement = groupElements[i];
      const layerName = element.getAttribute('label');
      layerNameList.push(layerName);
    }
    return layerNameList;
  }

  public destroy(): void {
    if (this.mainSvg) {
      try {
        this.mainSvg.destroy();
        delete this.mainSvg;
      } catch (err) {
        console.error('Unable to clean up lc-svg-viewer-control: ' + err);
      }
    }

  }

  public reset(): void {
    if (this.mainSvg) {
      this.mainSvg.reset();
      this.mainSvg.fit();
      this.mainSvg.center();
    }
  }

  public onSizeChanged(): void {
    if (this.mainSvg && this.mainSvgContainer && this.mainSvgContainer.nativeElement
      && this.mainSvgContainer.nativeElement.clientWidth && this.mainSvgContainer.nativeElement.clientHeight) {
      const currentZoomScale: number = this.mainSvg.getZoom();
      const panPoint: Point = this.mainSvg.getPan();
      const currentDimensions: Sizes = this.mainSvg.getSizes();

      this.mainSvg.resize();
      this.mainSvg.fit();
      this.mainSvg.center();

      const newDimensions: Sizes = this.mainSvg.getSizes();

      const widthScale: number = newDimensions.width / currentDimensions.width;
      const heightScale: number = newDimensions.height / currentDimensions.height;
      const scale: number = Math.min(widthScale, heightScale);

      const x: number = (panPoint.x * scale) + (newDimensions.width / scale - currentDimensions.width);
      const y: number = (panPoint.y * scale) + (newDimensions.height / scale - currentDimensions.height);

      this.mainSvg.zoom(currentZoomScale);

      this.mainSvg.pan({
        x: x,
        y: y
      });
    }
  }
}
