import { Options, ConfigDefaults, CsvConfigConsts } from 'angular7-csv/dist/Angular-csv';

//
// This code was copied from the AngularCsv class and is modified here to support
// writing a CSV file in a special format known to Excel so text fields with all numbers
// will not get automatically converted to a number or scientific notation.
//
// Excel will leave string fields surrounded with =" and " untouched, which will preserve
// leading zeroes in the spreadsheet display.
//
// Note that the original AngularCsv code was left as intact as possible while supporting the
// generation of the alternate Excel-friendly CSV - hence, some variable and method names reflect
// csv even though the class generates an alternate CSV output.
//
// The original AngularCsv class also had several lint errors that were fixed in this class.
//
export class LogicoleExportExcelCsv {

    constructor(DataJSON: any, filename: string, options?: any) {
        const config = options || {};

        this.data = typeof DataJSON !== 'object' ? JSON.parse(DataJSON) : DataJSON;

        this._options = objectAssign({}, ConfigDefaults, config);

        if (this._options.filename) {
            this._options.filename = filename;
        }

        this.generateCsv();
    }

    public fileName: string;
    public labels: Array<string>;
    public data: any[];

    private _options: Options;
    private csv = '';

    /**
     * Check if is Float
     * @param {any} input
     */
    public static isFloat(input: any) {
        return +input === input && (!isFinite(input) || Boolean(input % 1));
    }

    /**
     * Generate and Download Csv
     */
    private generateCsv() {
        if (this._options.useBom) {
            this.csv += CsvConfigConsts.BOM;
        }

        if (this._options.showTitle) {
            this.csv += this._options.title + '\r\n\n';
        }

        this.getHeaders();
        this.getBody();

        if (this.csv === '') {
            console.log('Invalid data');
            return;
        }

        if (this._options.noDownload) {
            return this.csv;
        }

        const blob = new Blob([this.csv], {'type': 'text/csv;charset=utf8;'});

        if (!this._options.filename.endsWith('.csv')) {
            this._options.filename += '.csv';
        }
        if (navigator.msSaveBlob) {
            const filename = this._options.filename.replace(/ /g, '_');
            navigator.msSaveBlob(blob, filename);
        } else {
            // const uri = 'data:attachment/csv;charset=utf-8,' + encodeURI(this.csv);
            const link = document.createElement('a');

            link.href = URL.createObjectURL(blob);

            link.setAttribute('visibility', 'hidden');
            link.download = this._options.filename.replace(/ /g, '_');

            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
        }
    }

    /**
     * Create Headers
     */
    public getHeaders(): void {
      if (this._options.headers.length > 0) {
          const { headers } = this._options;
          let row = headers.reduce((headerRow, header) => {
              return headerRow + '=' + this._options.quoteStrings + header + this._options.quoteStrings + ',';
          }, '');
          row = row.slice(0, -1);
          this.csv += row + CsvConfigConsts.EOL;
      }
    }

    /**
     * Create Body
     */
    public getBody() {
        for (let i = 0; i < this.data.length; i++) {
            let row = '';
            for (const field of Object.keys(this.data[i])) {
                row += this.formatData(this.data[i][field]) + ',';
            }

            row = row.slice(0, -1);
            this.csv += row + CsvConfigConsts.EOL;
        }
    }

    /**
     * Format Data
     * @param {any} data
     */
    public formatData(data: any) {

        if (this._options.decimalseparator === 'locale' && LogicoleExportExcelCsv.isFloat(data)) {
            return data.toLocaleString();
        }

        if (this._options.decimalseparator !== '.' && LogicoleExportExcelCsv.isFloat(data)) {
            return data.toString().replace('.', this._options.decimalseparator);
        }

        if (typeof data === 'string') {
            data = data.replace(/"/g, '""');
            if (this._options.quoteStrings || data.indexOf(',') > -1 || data.indexOf('\n') > -1 || data.indexOf('\r') > -1
              || data.indexOf('+') > -1 || data.indexOf('-') > -1 || data.indexOf('/') > -1 || data.indexOf('*') > -1 || data.indexOf('^') > -1
              || data.indexOf('(') > -1 || data.indexOf(')') > -1 || data.indexOf('&') > -1 || data.indexOf(':') > -1 ) {

                if (data.indexOf(',') > -1 || data.indexOf('+') > -1 || data.indexOf('-') > -1 || data.indexOf('/') > -1 || data.indexOf('*') > -1 || data.indexOf('^') > -1
                  || data.indexOf('(') > -1 || data.indexOf(')') > -1 || data.indexOf('&') > -1 || data.indexOf(':') > -1) {
                    data = this._options.quoteStrings + data + this._options.quoteStrings;
                } else {
                    data = '=' + this._options.quoteStrings + data + this._options.quoteStrings;
                }
            }
            return data;
        }

        if (this._options['nullToEmptyString']) {
            if (data === null) {
                data = '';
            }
            return data;
        }

        if (typeof data === 'boolean') {
            return data ? 'TRUE' : 'FALSE';
        }
        return data;
    }
}

const hasOwnProperty = Object.prototype.hasOwnProperty;
const propIsEnumerable = Object.prototype.propertyIsEnumerable;

/**
 * Convet to Object
 * @param {any} val
 */
function toObject(val: any) {
    if (val === null || val === undefined) {
        throw new TypeError('Object.assign cannot be called with null or undefined');
    }
    return Object(val);
}

/**
 * Assign data  to new Object
 * @param {any}   target
 * @param {any[]} ...source
 */
function objectAssign(target: any, ...source: any[]) {
    let from: any;
    const to = toObject(target);
    let symbols: any;

    for (let s = 1; s < arguments.length; s++) {
        from = Object(arguments[s]);

        for (const key in from) {
            if (hasOwnProperty.call(from, key)) {
                to[key] = from[key];
            }
        }

        if ((<any>Object).getOwnPropertySymbols) {
            symbols = (<any>Object).getOwnPropertySymbols(from);
            for (let i = 0; i < symbols.length; i++) {
                if (propIsEnumerable.call(from, symbols[i])) {
                    to[symbols[i]] = from[symbols[i]];
                }
            }
        }
    }
    return to;
}
