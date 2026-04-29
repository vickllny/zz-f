package com.vickllny.zz.app.domain.typehandlers;

import com.vickllny.zz.app.domain.enums.EnumCodeUtil;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

@MappedTypes(YesNoStatus.class)
public class YesNoStatusTypeHandler extends BaseTypeHandler<YesNoStatus> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, YesNoStatus parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i, parameter.getCode());
    }

    @Override
    public YesNoStatus getNullableResult(ResultSet rs, String columnName) throws SQLException {
        int code = rs.getInt(columnName);
        return rs.wasNull() ? null : EnumCodeUtil.fromCode(YesNoStatus.class, code);
    }

    @Override
    public YesNoStatus getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        int code = rs.getInt(columnIndex);
        return rs.wasNull() ? null : EnumCodeUtil.fromCode(YesNoStatus.class, code);
    }

    @Override
    public YesNoStatus getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        int code = cs.getInt(columnIndex);
        return cs.wasNull() ? null : EnumCodeUtil.fromCode(YesNoStatus.class, code);
    }
}
