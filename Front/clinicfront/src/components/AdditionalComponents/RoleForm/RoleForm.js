import React from "react";
import {MenuItem} from "@material-ui/core";
import StylesTextField from "../CustomTextField/StylesTextField";
import TextFieldCustomTypography from "../CustomTypography/TypesOfCustomTypography/TextFieldLabelCustomTypography";

export const RoleForm = (props) => {
    const {handleChange, role} = props;

    return (
        <StylesTextField
            fullWidth
            variant="outlined"
            label={
              <TextFieldCustomTypography
                primaryLabel={"Register As"}
                // secondaryLabel={"Register As"}
              />
            }
            select
            value={role}
            onChange={(event) => {
                handleChange(event.target.value)
            }}
        >
            <MenuItem value="doctor">
              <TextFieldCustomTypography
                primaryLabel={"Doctor"}
                // secondaryLabel={"Doctor"}
              />
            </MenuItem>
            <MenuItem value="patient">
              <TextFieldCustomTypography
                primaryLabel={"Patient"}
                // secondaryLabel={"Patient"}
              />
            </MenuItem>
            <MenuItem value="assistant">
              <TextFieldCustomTypography
                primaryLabel={"Assistant"}
                // secondaryLabel={"Assistant"}
              />
            </MenuItem>
        </StylesTextField>
    )
};