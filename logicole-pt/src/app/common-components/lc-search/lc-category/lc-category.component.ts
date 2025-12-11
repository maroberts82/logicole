import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {CategoryConfiguration} from '../../../models/category-configuration.model';
import {CategoryOption} from '../../../models/category-option.model';
import {LoggerService} from '@lc-services/*';
import {SearchConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-category',
  templateUrl: './lc-category.component.html',
  styleUrls: ['./lc-category.component.scss']
})
export class LcCategoryComponent implements OnInit, OnDestroy {

  @Input() public configuration: CategoryConfiguration;
  @Output() public optionClicked: EventEmitter<CategoryOption> = new EventEmitter<CategoryOption>();
  @Output() public optionsCleared: EventEmitter<string> = new EventEmitter<string>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public categoryId: string;
  public categoryHeadingId: string;
  public categoryBodyId: string;
  public categoryDataTarget: string;
  public categoryDataParent: string;
  public categoryExpanded: boolean;

  public initialTopCategoryOptions: Array<CategoryOption> = [];

  // for now, handle a category with up to 10 levels
  public categoryLevels: Array<Array<CategoryOption>> = [[], [], [], [], [], [], [], [], [], []];

  public displayLevel: Array<boolean> = [true, true, true, true, true, true, true, true, true, true];

  // stores one selected category option per level
  // sent to breadcrumb component as event data each time a new category option is selected
  public selectedCategoryOptions: Array<CategoryOption> = [];

  // used to filter the displayed category options to only those that match (contain) the text string
  public matchText: string = '';

  // used to calculate the current height of the category
  public heightPerCategoryOptionDisplayed: number = 19.5;
  public maxCategoryOptionsDisplayed: number = 12;
  public height: number;

  constructor(private logger: LoggerService) {
  }

  public ngOnInit(): void {
    this.initializeCollapseCard();
    this.initialize();
  }

  private initializeCollapseCard(): void {
    this.categoryId = 'category' + this.configuration.aggregationIdentifiers.map(value => value.substring(0, 4)).join('');
    this.categoryHeadingId = 'categoryHeading' + this.categoryId;
    this.categoryBodyId = 'categoryBody' + this.categoryId;
    this.categoryDataTarget = '#' + this.categoryBodyId;
    this.categoryDataParent = '#' + this.categoryId;
    this.categoryExpanded = !this.configuration.initializeAsCollapsed;
  }

  public initialize(): void {
    this.selectedCategoryOptions = [];
    this.categoryLevels = [[], [], [], [], [], [], [], [], [], []];
    if (!this.initialTopCategoryOptions.length) {
      this.configuration.topLevelInitialCategoryOptions$
        .pipe(takeUntil(this.destroy$))
        .subscribe(types => {
          types.sort();
          types.forEach(type => {
            this.initialTopCategoryOptions.push(new CategoryOption({
              type: this.configuration.displayLabel,
              optionValue: type,
              isSelected: false,
              level: 0,
              indent: ''
            }));
          });
          this.categoryLevels[0] = this.initialTopCategoryOptions.map(o => Object.assign(new CategoryOption(), o));
        },
        error => {
          this.logger.error(`Got an error loading top level category options for ${this.configuration.displayLabel}:${JSON.stringify(error)}`);
        },
        () => this.calculateHeight()
      );
    } else {
      this.categoryLevels[0] = this.initialTopCategoryOptions.map(o => Object.assign(new CategoryOption(), o));
    }
    this.matchText = '';
  }

  public buildFilters(): any {
    const fieldValues: any[] = [];
    this.selectedCategoryOptions.filter(option => option.optionValue).forEach(option => {
      const field = this.configuration.elasticSearchFieldNames[option.level];
      const value = (option.optionValue === SearchConstants.NO_VALUE) ? '' : option.optionValue;
      fieldValues.push({
        'field': field,
        'value': value
      });
    });

    return {
      'operator': 'and',
      'fieldValues': fieldValues
    };
  }

  private calculateHeight(): void {
    let categoryOptionsDisplayed = 0;
    const numberOfCategoryLevelsSelected = this.selectedCategoryOptions.length;
    if (numberOfCategoryLevelsSelected <= 4) {
      for (let i = 0; i <= numberOfCategoryLevelsSelected; i++) {
        categoryOptionsDisplayed += this.categoryLevels[i].length;
      }
      if (categoryOptionsDisplayed > this.maxCategoryOptionsDisplayed) {
        categoryOptionsDisplayed = this.maxCategoryOptionsDisplayed;
      }
    } else {
      categoryOptionsDisplayed = this.maxCategoryOptionsDisplayed;
    }

    this.height = categoryOptionsDisplayed * this.heightPerCategoryOptionDisplayed;
  }

  public determineIndentation(level: number): string {
    let returnValue: string = '';
    const fourSpaces: string = '\u00A0\u00A0\u00A0\u00A0';
    for (let i = 0; i < level; i++) {
      returnValue += fourSpaces;
    }
    return returnValue;
  }

  public populate(numberOfCategorySelections: number, abiAggregations: any, numberOfSearchResults: number) {
    const categoryLevels: Array<Array<CategoryOption>> = this.categoryLevels;

    // Working from the one sub-level lower than the level with a selection - up the hierarchy
    for (let i = this.selectedCategoryOptions.length; i >= 0; i--) {
      const indent = this.determineIndentation(i);
      const foundSelectedCategoryOption = this.categoryLevels[i].filter(option => option.isSelected).length > 0;

      // On a given level, if no category options are selected then we need to update them
      // with the appropriate aggregation from the latest search result
      if (!foundSelectedCategoryOption) {

        // if we are handling a UNSPSC Segment and there are no search results, need to reinitialize
        if (i === 0 && numberOfSearchResults === 0) {
          this.initialize();
        } else {
          // initialize the level's categoryLevels that we are going to update
          categoryLevels[i] = [];

          if (abiAggregations && abiAggregations[this.configuration.aggregationIdentifiers[i]] && abiAggregations[this.configuration.aggregationIdentifiers[i]].buckets) {
            const values = abiAggregations[this.configuration.aggregationIdentifiers[i]].buckets;
            for (let j = 0; j < values.length; j++) {
              const option: CategoryOption = new CategoryOption();
              option.type = this.configuration.displayLabel;
              option.optionValue = (values[j].key === '') ? SearchConstants.NO_VALUE : values[j].key;
              option.isSelected = false;
              option.level = i;
              option.indent = indent;
              categoryLevels[i].push(option);
            }
          }
          this.categoryLevels[i] = categoryLevels[i];
        }
      } else {
        // there is a selection on this level
        if (numberOfCategorySelections > 1) {
          // update the category option values on this level where there is a selection

          // initialize the level's categoryLevels that we are going to update
          categoryLevels[i] = [];

          if (abiAggregations && abiAggregations[this.configuration.aggregationIdentifiers[i]] && abiAggregations[this.configuration.aggregationIdentifiers[i]].buckets) {
            const values = abiAggregations[this.configuration.aggregationIdentifiers[i]].buckets;
            for (let j = 0; j < values.length; j++) {
              const option: CategoryOption = new CategoryOption();
              option.type = this.configuration.displayLabel;
              option.optionValue = values[j].key;
              option.isSelected = option.optionValue === this.selectedCategoryOptions[i].optionValue;
              option.level = i;
              option.indent = indent;
              categoryLevels[i].push(option);
            }
          }
          this.categoryLevels[i] = categoryLevels[i];
        }
      }
    }

    for (let i = 0; i < 10; i++) {
      this.displayLevel[i] = true;
    }

    this.calculateHeight();
  }

  // there can only be one category option selected for a given level
  // also reset all sub-category options to not selected
  public setSelectedCategoryOptionForGivenLevel(categoryOption: CategoryOption) {
    this.displayLevel[categoryOption.level + 1] = false;

    this.categoryLevels[categoryOption.level].forEach(option => {
      if (option.optionValue === categoryOption.optionValue) {
        option.isSelected = !option.isSelected;
      } else {
        option.isSelected = false;
      }
    });
    for (let i = categoryOption.level + 1; i < this.configuration.aggregationIdentifiers.length; i++) {
      if (this.categoryLevels[i] !== []) {
        this.categoryLevels[i].forEach(option => option.isSelected = false);
      }
    }

    this.buildSelectedCategoryOptions();

    this.optionClicked.emit(categoryOption);
  }

  private buildSelectedCategoryOptions(): void {
    let foundSelectedCategoryOptionForThisLevel: boolean = false;
    this.selectedCategoryOptions = [];

    for (let i = 0; i < this.categoryLevels.length; i++) {
      let n: number = 0;
      for (n = 0; n < this.categoryLevels[i].length; n++) {
        if (this.categoryLevels[i][n].isSelected === true) {
          foundSelectedCategoryOptionForThisLevel = true;
          break;
        }
      }
      if (foundSelectedCategoryOptionForThisLevel) {
        this.selectedCategoryOptions[i] = this.categoryLevels[i][n];
        foundSelectedCategoryOptionForThisLevel = false;
      }
    }
  }

  public togglePanel(): void {
    this.categoryExpanded = !this.categoryExpanded;
  }

  public clearSelectedCategoryOptions(): void {
    this.initialize();
    this.optionsCleared.emit(this.configuration.displayLabel);
  }

  public getOptions() {
    if (this.matchText) {
      return this.getFilteredOptions();
    } else {
      return this.categoryLevels[0];
    }
  }

  private getFilteredOptions() {
    return this.categoryLevels[0].filter(option => option.optionValue.toUpperCase().includes(this.matchText.toUpperCase()));
  }

  public trackByValue(index: number, option: CategoryOption) {
    return option.optionValue;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
