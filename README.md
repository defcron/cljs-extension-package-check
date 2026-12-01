# ClojureScript extension package check

This prototype checks whether common Manifest V3 asset paths exist in an
unpacked Chrome extension. It reports missing references from background
workers, action popups and icons, options pages, content scripts and styles,
and the default locale. Matching is case-sensitive for consistent results
across build hosts.

Run it with Node.js and npm.

```sh
npx --yes nbb@1.6.215 -cp src -m extension-check.core /path/to/unpacked-extension
npx --yes nbb@1.6.215 -cp src test/check.cljs
```

Exit status 0 means the checked assets exist, 1 means an asset is missing,
and 2 means the manifest or package could not be read as expected. Check the
actual build directory you will package. The prototype does not inspect ZIP
archives, validate the complete manifest schema, or load an extension in a browser.

## Book a release review

For ZIP package checks and browser testing, [book a C$1,000 Chrome and Firefox
release review](https://extension-release-review.defcronyke.workers.dev/#extension-qa).
The review covers one release, a permission comparison, and up to three agreed
workflows in both browsers. The booking page includes a sample report and lists
the available payment options.

Contact [Jeremy Carter](mailto:jeremy@jeremycarter.ca) with your project link and
target release date.

## Support development

Use [GitHub Sponsors](https://github.com/sponsors/defcron) to support
maintenance, additional Manifest V3 fixtures, and release checks for this project.
