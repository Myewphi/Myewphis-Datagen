*Myewphi's Datagen allows you to create template files that will have variants of each template generated in a mirrors folder path for each template values file provided.*

If you want to use this program, just download the Datagen.jar. Running it once will create a config.json in the folder the jar is in and from there you can specify folder paths for your template files, template value files, and the folder you want your generated data to generate in.

Somewhat more detailed explanation of what's going on:
- Templates
  - The json files you want copied and modified. Will replace all instances of strings defined in a template values file with a different string. File names and directories will also be affected by template replacements, with new folders being generated automatically when necessary
  - For example; replacing all instances of WOODTYPE with Redwood.
- Template Values
  - A collection of keys to replace and values to replace them with. Multiple template value files can be made, with each template values file being run through in turn when generating new files. Any template values file can use any string as a key for replacements, and you do not need each file to list the same keys as other files!
  - For example; "WOODTYPE": "Redwood" would replace all instances of WOODTYPE with Redwood.

No AI has been used in this project, or will ever be used in this project.
