import {Component, Input, OnInit} from '@angular/core';
import {AngularCsv} from 'angular7-csv/dist/Angular-csv';
import {LogicoleExportExcelCsv} from './lc-export-excel-csv/logicole-export-excel-csv';
import {CurrencyPipe} from '@angular/common';

@Component({
  selector: 'lc-export-file',
  templateUrl: './lc-export-file.component.html',
  providers: [CurrencyPipe]
})
export class LcExportFileComponent implements OnInit {
  @Input() public title: string;
  @Input() public jsonData: Array<any> = [];
  @Input() public fileName: string;
  @Input() public generateHeaders: boolean = false;
  @Input() public lcExportJsonColumns: Array<any> = [];
  @Input() public exportAsExcelCsv: boolean = false;
  @Input() public forOfficialUseOnlyHeader: boolean;
  @Input() public extraRows: Array<any> = [];
  @Input() public filterRowsWithNullValue: boolean = false;
  @Input() public jsonDotNotationPathToNonNullFieldToFilter: string = null;

  public result = {};
  public exportDataMessage: string = 'Export data as CSV';
  private forOfficialUseOnlyMessage: string = 'FOR OFFICIAL USE ONLY';

  constructor(private currencyPipe: CurrencyPipe) {
  }

  public ngOnInit() {
    if (this.exportAsExcelCsv) {
      this.exportDataMessage = 'Export data to Excel';
    }
  }

  public onExport() {
    let data: Array<any> = this.jsonData;

    if (this.filterRowsWithNullValue) {
      data = this.removeEntriesWithNullValuedProperty(data);
    }
    data = this.flattenData(data);
    const titles = [];
    let firstFieldName = '';

    if (this.lcExportJsonColumns.length > 0) {
      data = this.formatData(data);
      if (data.length > 0 && this.generateHeaders) {
        firstFieldName = this.lcExportJsonColumns[0].fieldName;

        for (let i = 0, len = this.lcExportJsonColumns.length; i < len; i++) {
          titles.push(this.lcExportJsonColumns[i].header);
        }
      }
    } else if (data.length > 0 && this.generateHeaders) {
      Object.keys(data[0]).forEach(p => {
        titles.push(p);
      });

      firstFieldName = titles[0];
    }

    const options = {
      fieldSeparator: (this.exportAsExcelCsv) ? '\t' : ',',
      decimalseparator: '.',
      showLabels: this.generateHeaders,
      showTitle: false,
      useBom: true,
      headers: titles,
      title: null
    };

    if (this.exportAsExcelCsv) {
      options.useBom = false;
    }

    if (this.extraRows && this.extraRows.length > 0){
      this.extraRows.forEach(extraRow => data.push(extraRow));
    }

    if (this.forOfficialUseOnlyHeader) {
      options.title = this.forOfficialUseOnlyMessage;
      options.showTitle = true;
    } else {
      data.push({});
      data.push(this.createForOfficialUseFooter(firstFieldName));
    }

    const obj = (this.exportAsExcelCsv) ? new LogicoleExportExcelCsv(data, this.fileName, options) : new AngularCsv(data, this.fileName, options);
  }

  private createForOfficialUseFooter(fieldName: string): any {
    const forOfficialUseRow = {};
    forOfficialUseRow[fieldName] = this.forOfficialUseOnlyMessage;
    return forOfficialUseRow;
  }

  private removeEntriesWithNullValuedProperty(data: Array<any>): Array<any> {
    let resultArray = data;
    if (data?.length && this.jsonDotNotationPathToNonNullFieldToFilter) {
      resultArray = data.filter(entry => this.resolveJsonValueAtPath(entry, this.jsonDotNotationPathToNonNullFieldToFilter)  !== null);
    }
    return resultArray;
  }


  private resolveJsonValueAtPath(data: any, jsonDotNotationPath: string): any {
    if (data && jsonDotNotationPath) {
      const fields: string[] = jsonDotNotationPath.split('.');
      let value = data;
      for (let i = 0, len = fields.length; i < len; ++i) {
        if (value == null) {
          return null;
        } else {
          const attrName: string = fields[i].match(/\d+/g)?.[0];
          if (attrName != null) {
            const property = fields[i].match(/^\w+/g);
            value = value[property.index][attrName];
          } else {
            value = value[fields[i]];
          }
        }
      }
      return value;
    } else {
      return null;
    }
  }

  public flattenData(data: Array<any>) {
    const resultArray = [];
    for (let j = 0, len = data.length; j < len; j++) {
      this.result = {};
      this.recurse(data[j], '');
      resultArray.push(this.result);
    }
    return resultArray;
  }

  public formatData(data: Array<any>) {
    const resultArray = [];
    for (let j = 0, len = data.length; j < len; j++) {
      const dataObject = data[j];
      this.result = {};
      for (let i = 0, len = this.lcExportJsonColumns.length; i < len; i++) {
        const headerName = this.lcExportJsonColumns[i].header.replace(/\s+/g, '');
        if (dataObject[this.lcExportJsonColumns[i].fieldName] !== undefined && dataObject[this.lcExportJsonColumns[i].fieldName] !== null) {
          switch (this.lcExportJsonColumns[i].dataType) {
            case 'date':
              const asDate = new Date(dataObject[this.lcExportJsonColumns[i].fieldName]);
              this.result[headerName] = asDate.toLocaleDateString();
              break;
            case 'boolean':
              if (dataObject[this.lcExportJsonColumns[i].fieldName]) {
                this.result[headerName] = this.lcExportJsonColumns[i].booleanTrue || 'Active';
              } else {
                this.result[headerName] = this.lcExportJsonColumns[i].booleanFalse || 'Inactive';
              }
              break;
            case 'money':
              const money: number = dataObject[this.lcExportJsonColumns[i].fieldName];
              this.result[headerName] = this.currencyPipe.transform(money, 'USD', 'symbol', '1.2-2');
              break;
            case 'dollars':
              const dollars: number = dataObject[this.lcExportJsonColumns[i].fieldName];
              this.result[headerName] = this.currencyPipe.transform(dollars, 'USD', 'symbol', '1.0-0');
              break;
            default:
              const dataVal: any = dataObject[this.lcExportJsonColumns[i].fieldName];
              this.result[headerName] = dataVal;
          }
        } else {
          this.result[headerName] = '';
        }
      }
      resultArray.push(this.result);
    }
    return resultArray;
  }

  private recurse(cur, prop) {
    if (Object(cur) !== cur) {
      this.result[prop] = cur;
    } else if (Array.isArray(cur)) {
      for (let i = 0, l = cur.length; i < l; i++) {
        this.recurse(cur[i], prop ? prop + '.' + i : '' + i);
        if (l === 0) {
          this.result[prop] = [];
        }
      }
    } else {
      let isEmpty = true;
      Object.keys(cur).forEach(p => {
        isEmpty = false;
        this.recurse(cur[p], prop ? prop + '.' + p : p);
      });
      if (isEmpty && prop) {
        this.result[prop] = {};
      }
    }
  }

}
