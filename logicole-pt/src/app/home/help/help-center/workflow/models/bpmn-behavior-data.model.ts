import {StyleSet} from './style-set.model';

export class BpmnBehaviorData {
  public static HOVER_NOT_SELECTED: number = 0;
  public static HOVER_SELECTED: number = 1;
  public static NOT_HOVER_SELECTED: number = 2;
  public static NOT_HOVER_NOT_SELECTED: number = 3;

  public static styleSetNone: StyleSet = new StyleSet({});

  public rawData: any;
  public wfTitle: string;
  public dfltElemBehavior: string;
  public bpmnElemData: { [key: string]: any } = {};
  public namedElementStyles: StyleSet[];
  public overlayStyleSets: StyleSet[];
  public dfltDiagramStyle: any;
  public dfltTypeStyles: any;

  constructor(obj?: any) {
    this.rawData = obj || {};
    this.wfTitle = obj && obj.wfTitle || 'Title';
    this.dfltElemBehavior = obj && obj.dfltElemBehavior || 'clickFocus';
    this.dfltDiagramStyle = obj.dfltDiagramStyle;
    this.dfltTypeStyles = obj.dfltTypeStyles;
    this.namedElementStyles = this.readStyleSets(obj && obj.namedElementStyles || []);
    this.overlayStyleSets = this.readStyleSets(obj && obj.overlayStyleSets || []);
    this.bpmnElemData = obj.bpmnElemData;
  }

  public static getAppliesToKey(hover: boolean, selected: boolean): number {
    if (hover && !selected) {
      return BpmnBehaviorData.HOVER_NOT_SELECTED;
    } else if (hover && selected) {
      return BpmnBehaviorData.HOVER_SELECTED;
    } else if (!hover && selected) {
      return BpmnBehaviorData.NOT_HOVER_SELECTED;
    } else if (!hover && !selected) {
      return BpmnBehaviorData.NOT_HOVER_NOT_SELECTED;
    }
    return 0;
  }


  public static getBlankBehavior(): BpmnBehaviorData {
    return new BpmnBehaviorData({
      'wfTitle': 'No Title',
      'dfltElemBehavior': 'default',
      'dfltDiagramStyle': {
        'name': 'Diagram Default',
        'stroke': 'black',
        'fill': 'white'
      },
      'namedElementStyles': [
        {
          'name': 'stdSelected',
          'classname': '',
          'strokeWidth': 4,
          'stroke': 'blue',
          'fill': '#cccccc',
          'color': 'black'
        },
        {
          'name': 'hasData',
          'classname': '',
          'strokeWidth': 2,
          'stroke': 'blue',
          'fill': 'white',
          'color': 'black'
        },
        {
          'name': 'hasDataHover',
          'classname': '',
          'strokeWidth': 4,
          'stroke': 'blue',
          'fill': 'white',
          'color': 'black'
        }
      ],
      'overlayStyleSets': [
        {
          'name': 'stdOverlay',
          'classname': '',
          'strokeWidth': '',
          'stroke': '',
          'fill': '',
          'color': ''
        }
      ],
      'dfltTypeStyles': [
        {
          'name': 'bpmn:DataObjectReference',
          'stroke': 'black',
          'fill': 'blue',
          'color': 'red'
        },
        {
          'name': 'bpmn:Lane',
          'stroke': 'black',
          'fill': 'white',
          'color': 'red'
        }
      ],
      'bpmnElemData': {}
    });
  }

  public getBpmnElemStyleSet(name: string): StyleSet {
    return this.getStyleSet(this.namedElementStyles, name);
  }

  public getOverlayStyleSet(name: string): StyleSet {
    return this.getStyleSet(this.overlayStyleSets, name);
  }

  private readStyleSets(stylesData: any): StyleSet[] {
    const sets = [];
    for (let i = 0; i < stylesData.length; i++) {
      sets.push(new StyleSet(stylesData[i]));
    }
    return sets;
  }

  private getStyleSet(sets: StyleSet[], name: string): StyleSet {
    for (let i = 0; i < sets.length; i++) {
      if (sets[i] && (sets[i].name === name)) {
        return sets[i];
      }
    }
    return null;
  }

  public update(data: any): string {
    let discrepancy: string;
    if (data.changeType === 'styleValueChange') {
      if (data.setType === 'diagramDflt') {
        this.dfltDiagramStyle[data.attrName] = data.attrValue;
      } else if (data.setType === 'typeDflt') {
        this.changeStyle(this.dfltTypeStyles, data);
      } else if (data.setType === 'namedStyle') {
        this.changeStyle(this.namedElementStyles, data);
      } else {
        discrepancy = 'Unsupported BpmnBehavior setType - ' + data.setType;
      }
    } else if (data.changeType === 'dfltBehavior') {
      // Not really necessary because the component sets this on directly
      this.dfltElemBehavior = data.attrValue;
    } else {
      discrepancy = 'Unsupported BpmnBehavior changeType - ' + data.changeType;
    }
    return discrepancy;
  }

  private changeStyle(styleSets: StyleSet[], data: any) {
    const styleSet = this.getStyleSet(styleSets, data.setParam);
    if (styleSet) {
      styleSet[data.attrName] = data.attrValue;
    } else {
//      this.logger.warn('No StyleSet for ' + data.setParam);
    }
  }

  public getJSONString() {
    const o: any = {};
    o.wfTitle = this.wfTitle;
    o.dfltElemBehavior = this.dfltElemBehavior;
    o.dfltDiagramStyle = this.dfltDiagramStyle;
    o.namedElementStyles = this.namedElementStyles;
    o.overlayStyleSets = this.overlayStyleSets;
    o.dfltTypeStyles = this.dfltTypeStyles;
    o.bpmnElemData = {};
    for (const key in this.bpmnElemData) {
      if (this.bpmnElemData.hasOwnProperty(key)) {
        let b = this.bpmnElemData[key];
        if (b.getSaveObj) {
          b = b.getSaveObj();
        }
        if (b) {
          o.bpmnElemData[key] = b;
        }
      }
    }
    return JSON.stringify(o, null, 4);
  }

}
