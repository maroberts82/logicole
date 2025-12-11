'use strict';

import {ManufacturerSearch} from '../models/manufacturer-search.model';

export default function Refine() {
    return function (input: Array<ManufacturerSearch>, selections: Array<any>, targetSelection: string, targetColumn: string, matchType: string): Array<any> {
        const out = [];
        if (!input || input.length === 0 || !selections || selections.length === 0) {
            return input;
        }
        return out;
    };
}
